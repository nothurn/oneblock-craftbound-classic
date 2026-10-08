package com.craftbound.oneblock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.joml.Vector3f;

public final class OneBlockRemnants {
   private static final double COLLECTION_DISTANCE_SQ = 4.0;
   private static final long MESSAGE_COOLDOWN_TICKS = 100L;
   private static final long ACTIONBAR_INTERVAL_TICKS = 20L;
   private static final long AMBIENT_SOUND_COOLDOWN_TICKS = 160L;
   private static final long VISUAL_INTERVAL_TICKS = 10L;
   private static final long CRITICAL_REMAINING_TICKS = 300L;
   private static final int POSITION_ATTEMPTS = 32;
   private static final int MARKER_Y_OFFSET_ABOVE_ONE_BLOCK = 5;
   private static final Vector3f REMNANT_DUST_COLOR = new Vector3f(0.32F, 0.1F, 0.48F);
   private static final Map<UUID, Long> NEXT_NON_OWNER_MESSAGE_GAME_TIME = new HashMap<>();
   private static final Map<UUID, Long> NEXT_AMBIENT_SOUND_GAME_TIME = new HashMap<>();
   private static final Set<UUID> OWNERS_WITH_ACTIONBAR = new HashSet<>();

   private OneBlockRemnants() {
   }

   public static boolean captureVoidDeath(ServerPlayer player, LivingDropsEvent event) {
      List<ItemStack> storedItems = copyDrops(event);
      if (storedItems.isEmpty()) return false;
      ServerLevel level = player.serverLevel();
      OneBlockSavedData data = OneBlockSavedData.get(level);
      Optional<BlockPos> markerPos = findMarkerPos(level, data, level.getRandom());
      if (markerPos.isEmpty()) return false;
      SoulRemnantPolicy.DecayTimes times = decayTimes();
      long now = System.currentTimeMillis();
      data.addVoidRemnant(player.getUUID(), level.dimension().location().toString(), markerPos.get(), storedItems,
         level.getGameTime(), now, SoulRemnantPolicy.expiryEpochMillis(now, times.expiryTicks()));
      event.getDrops().clear();
      OneBlockPresentation.announceRemnantCreated(player, markerPos.get(), itemCount(storedItems));
      updateActionBar(player, now);
      return true;
   }

   public static void tick(ServerLevel level, OneBlockSavedData data) {
      long gameTime = level.getGameTime();
      long now = System.currentTimeMillis();
      SoulRemnantPolicy.DecayTimes times = decayTimes();
      for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : data.getVoidRemnants().entrySet()) {
         UUID remnantId = entry.getKey();
         OneBlockSavedData.VoidRemnant remnant = ensureAbsoluteTimes(data, remnantId, entry.getValue(), gameTime, now, times);
         if (now >= remnant.expiresEpochMillis()) {
            expire(level, data, remnantId, remnant);
            continue;
         }
         if (!level.dimension().location().toString().equals(remnant.dimensionId())) continue;
         BlockPos pos = remnant.pos();
         if (level.hasChunkAt(pos)) {
            long remaining = SoulRemnantPolicy.remainingTicks(now, remnant.expiresEpochMillis());
            if (gameTime % VISUAL_INTERVAL_TICKS == 0L) spawnRemnantParticles(level, pos, gameTime, remaining);
            playAmbientSoundWhenNear(level, remnantId, pos, gameTime);
            tickDecay(level, data, remnantId, remnant, remaining, times);
            checkNearbyPlayers(level, data, remnantId, remnant, pos);
         }
      }
      if (level == level.getServer().overworld() && gameTime % ACTIONBAR_INTERVAL_TICKS == 0L) {
         updateAllActionBars(level.getServer(), now);
      }
   }

   public static boolean forceCreate(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      OneBlockSavedData data = OneBlockSavedData.get(level);
      Optional<BlockPos> markerPos = findMarkerPos(level, data, level.getRandom());
      if (markerPos.isEmpty()) return false;
      List<ItemStack> items = List.of(new ItemStack(Items.BREAD), new ItemStack(Items.BONE, 2));
      SoulRemnantPolicy.DecayTimes times = decayTimes();
      long now = System.currentTimeMillis();
      data.addVoidRemnant(player.getUUID(), level.dimension().location().toString(), markerPos.get(), items,
         level.getGameTime(), now, SoulRemnantPolicy.expiryEpochMillis(now, times.expiryTicks()));
      OneBlockPresentation.announceRemnantCreated(player, markerPos.get(), itemCount(items));
      updateActionBar(player, now);
      return true;
   }

   public static int clearForPlayer(ServerPlayer player) {
      int removed = 0;
      for (ServerLevel level : player.getServer().getAllLevels()) removed += OneBlockSavedData.get(level).clearVoidRemnants(player.getUUID());
      clearActionBar(player);
      return removed;
   }

   public static void clearAll(ServerLevel level, OneBlockSavedData data) {
      Set<UUID> owners = new HashSet<>();
      for (OneBlockSavedData.VoidRemnant remnant : data.getVoidRemnants().values()) owners.add(remnant.ownerId());
      data.clearAllVoidRemnants();
      NEXT_NON_OWNER_MESSAGE_GAME_TIME.clear();
      NEXT_AMBIENT_SOUND_GAME_TIME.clear();
      for (UUID ownerId : owners) {
         ServerPlayer owner = level.getServer().getPlayerList().getPlayer(ownerId);
         if (owner != null) updateActionBar(owner, System.currentTimeMillis());
      }
   }

   public static Optional<OneBlockSavedData.VoidRemnant> getPlayerRemnant(ServerPlayer player) {
      return getPlayerRemnants(player).stream().map(TrackedRemnant::remnant)
         .min(Comparator.comparingLong(OneBlockSavedData.VoidRemnant::expiresEpochMillis));
   }

   public static int getPlayerRemnantCount(ServerPlayer player) {
      return getPlayerRemnants(player).size();
   }

   public static long remainingSeconds(OneBlockSavedData.VoidRemnant remnant) {
      return (SoulRemnantPolicy.remainingTicks(System.currentTimeMillis(), remnant.expiresEpochMillis()) + 19L) / 20L;
   }

   private static List<ItemStack> copyDrops(LivingDropsEvent event) {
      List<ItemStack> result = new ArrayList<>();
      for (ItemEntity drop : event.getDrops()) if (!drop.getItem().isEmpty()) result.add(drop.getItem().copy());
      return result;
   }

   private static Optional<BlockPos> findMarkerPos(ServerLevel level, OneBlockSavedData data, RandomSource random) {
      BlockPos center = data.getOneBlockPos().orElse(OneBlockCore.DEFAULT_STARTER_CENTER);
      int preferredY = Mth.clamp(center.getY() + MARKER_Y_OFFSET_ABOVE_ONE_BLOCK,
         level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - 2);
      for (int attempt = 0; attempt < POSITION_ATTEMPTS; attempt++) {
         Optional<BlockPos> pos = validVerticalCandidate(level, center,
            SoulRemnantPolicy.ringOffset(random.nextDouble(), random.nextDouble()), preferredY);
         if (pos.isPresent()) return pos;
      }
      for (int index = 0; index < 32; index++) {
         Optional<BlockPos> pos = validVerticalCandidate(level, center, SoulRemnantPolicy.ringOffset(index / 32.0, 0.5), preferredY);
         if (pos.isPresent()) return pos;
      }
      return Optional.empty();
   }

   private static Optional<BlockPos> validVerticalCandidate(ServerLevel level, BlockPos center, SoulRemnantPolicy.RingOffset offset, int preferredY) {
      if (!SoulRemnantPolicy.isInsideRing(offset.x(), offset.z())) return Optional.empty();
      for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3, 4, -4}) {
         BlockPos pos = new BlockPos(center.getX() + offset.x(), preferredY + dy, center.getZ() + offset.z());
         if (isValidMarkerPosition(level, pos)) return Optional.of(pos);
      }
      return Optional.empty();
   }

   private static boolean isValidMarkerPosition(ServerLevel level, BlockPos pos) {
      if (!level.isInWorldBounds(pos) || pos.getY() <= level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight() - 1) return false;
      return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
         && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
   }

   private static OneBlockSavedData.VoidRemnant ensureAbsoluteTimes(OneBlockSavedData data, UUID id,
      OneBlockSavedData.VoidRemnant remnant, long gameTime, long now, SoulRemnantPolicy.DecayTimes times) {
      if (remnant.createdEpochMillis() > 0L && remnant.expiresEpochMillis() > 0L) return remnant;
      long elapsed = Math.max(0L, Math.min(times.expiryTicks(), gameTime - remnant.createdGameTime()));
      long created = now - elapsed * SoulRemnantPolicy.MILLIS_PER_TICK;
      data.initializeVoidRemnantTimes(id, created, SoulRemnantPolicy.expiryEpochMillis(created, times.expiryTicks()));
      return data.getVoidRemnant(id).orElse(remnant);
   }

   private static void checkNearbyPlayers(ServerLevel level, OneBlockSavedData data, UUID id,
      OneBlockSavedData.VoidRemnant remnant, BlockPos pos) {
      for (ServerPlayer player : level.players()) {
         if (player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5) <= COLLECTION_DISTANCE_SQ) {
            if (player.getUUID().equals(remnant.ownerId())) recover(level, data, id);
            else sendCooldownMessage(player, "This soul remnant is not yours.");
         }
      }
   }

   private static void recover(ServerLevel level, OneBlockSavedData data, UUID id) {
      Optional<OneBlockSavedData.VoidRemnant> claimed = data.takeVoidRemnant(id);
      if (claimed.isEmpty()) return;
      OneBlockSavedData.VoidRemnant remnant = claimed.get();
      ServerPlayer player = level.getServer().getPlayerList().getPlayer(remnant.ownerId());
      if (player == null) return;
      spawnCollectionImplosion(level, remnant.pos());
      for (ItemStack stack : remnant.items()) {
         ItemStack copy = stack.copy();
         if (!player.getInventory().add(copy) || !copy.isEmpty()) dropOverflow(level, remnant.pos(), player, copy);
      }
      OneBlockPresentation.announceRemnantRecovered(player, remnant.itemCount());
      updateActionBar(player, System.currentTimeMillis());
   }

   private static void tickDecay(ServerLevel level, OneBlockSavedData data, UUID id, OneBlockSavedData.VoidRemnant remnant,
      long remaining, SoulRemnantPolicy.DecayTimes times) {
      long age = Math.max(0L, times.expiryTicks() - remaining);
      if (remnant.decayStage() < 2 && age >= times.stage2Ticks()) {
         applyDecayStage(level, data, id, remnant, 2, 1, "Tools and valuables have decayed away.");
      } else if (remnant.decayStage() < 1 && age >= times.stage1Ticks()) {
         applyDecayStage(level, data, id, remnant, 1, 0, "Common materials have decayed away.");
      }
   }

   private static void applyDecayStage(ServerLevel level, OneBlockSavedData data, UUID id, OneBlockSavedData.VoidRemnant remnant,
      int stage, int maxPriority, String description) {
      List<ItemStack> remaining = new ArrayList<>();
      boolean removed = false;
      for (ItemStack stack : remnant.items()) {
         if (decayPriority(stack) <= maxPriority) removed = true;
         else remaining.add(stack);
      }
      data.updateVoidRemnantDecay(id, remaining, stage);
      ServerPlayer owner = level.getServer().getPlayerList().getPlayer(remnant.ownerId());
      if (removed && owner != null) OneBlockPresentation.announceRemnantDecayStage(owner, stage, description);
   }

   private static void expire(ServerLevel level, OneBlockSavedData data, UUID id, OneBlockSavedData.VoidRemnant snapshot) {
      if (data.takeVoidRemnant(id).isEmpty()) return;
      spawnExpirationEffect(level, snapshot.pos());
      ServerPlayer owner = level.getServer().getPlayerList().getPlayer(snapshot.ownerId());
      if (owner != null) {
         OneBlockPresentation.announceRemnantExpired(owner);
         updateActionBar(owner, System.currentTimeMillis());
      }
   }

   private static SoulRemnantPolicy.DecayTimes decayTimes() {
      return SoulRemnantPolicy.decayTimes(OneBlockConfig.REMNANT_SETTINGS.decayStage1Ticks.get(),
         OneBlockConfig.REMNANT_SETTINGS.decayStage2Ticks.get(), OneBlockConfig.REMNANT_SETTINGS.decayStage3Ticks.get());
   }

   private static List<TrackedRemnant> getPlayerRemnants(ServerPlayer player) {
      List<TrackedRemnant> result = new ArrayList<>();
      for (ServerLevel level : player.getServer().getAllLevels()) {
         OneBlockSavedData data = OneBlockSavedData.get(level);
         for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : data.getVoidRemnantsForPlayer(player.getUUID()).entrySet()) {
            result.add(new TrackedRemnant(level, entry.getValue()));
         }
      }
      return result;
   }

   private static void updateAllActionBars(MinecraftServer server, long now) {
      Set<UUID> online = new HashSet<>();
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         online.add(player.getUUID());
         updateActionBar(player, now);
      }
      OWNERS_WITH_ACTIONBAR.retainAll(online);
   }

   private static void updateActionBar(ServerPlayer player, long now) {
      List<TrackedRemnant> remnants = getPlayerRemnants(player);
      Optional<TrackedRemnant> urgent = remnants.stream().min(Comparator.comparingLong(value -> value.remnant().expiresEpochMillis()));
      if (urgent.isEmpty()) {
         clearActionBar(player);
         return;
      }
      TrackedRemnant selected = urgent.get();
      long seconds = (SoulRemnantPolicy.remainingTicks(now, selected.remnant().expiresEpochMillis()) + 19L) / 20L;
      String distance = player.serverLevel() == selected.level()
         ? Math.round(Math.sqrt(player.distanceToSqr(selected.remnant().pos().getX() + 0.5, selected.remnant().pos().getY() + 0.7, selected.remnant().pos().getZ() + 0.5))) + "m"
         : "another dimension";
      String count = remnants.size() > 1 ? " (" + remnants.size() + " active)" : "";
      String timer = String.format("%d:%02d", seconds / 60L, seconds % 60L);
      player.displayClientMessage(Component.literal("Soul Remnant" + count + " • ").withStyle(ChatFormatting.AQUA)
         .append(Component.literal(distance).withStyle(ChatFormatting.WHITE))
         .append(Component.literal(" • " + timer).withStyle(seconds <= 15L ? ChatFormatting.RED : ChatFormatting.AQUA)), true);
      OWNERS_WITH_ACTIONBAR.add(player.getUUID());
   }

   private static void clearActionBar(ServerPlayer player) {
      if (OWNERS_WITH_ACTIONBAR.remove(player.getUUID())) player.displayClientMessage(Component.empty(), true);
   }

   private static void playAmbientSoundWhenNear(ServerLevel level, UUID id, BlockPos pos, long gameTime) {
      if (gameTime < NEXT_AMBIENT_SOUND_GAME_TIME.getOrDefault(id, 0L)
         || level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 12.0, false) == null) return;
      level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.AMBIENT, 0.12F, 0.55F);
      NEXT_AMBIENT_SOUND_GAME_TIME.put(id, gameTime + AMBIENT_SOUND_COOLDOWN_TICKS);
   }

   private static void spawnRemnantParticles(ServerLevel level, BlockPos pos, long gameTime, long remaining) {
      double x = pos.getX() + 0.5, y = pos.getY() + 0.85, z = pos.getZ() + 0.5;
      boolean critical = remaining <= CRITICAL_REMAINING_TICKS;
      level.sendParticles(new DustParticleOptions(REMNANT_DUST_COLOR, critical ? 2.2F : 1.7F), x, y, z, critical ? 3 : 2, 0.08, 0.12, 0.08, 0.002);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.08, z, critical ? 2 : 1, 0.05, 0.08, 0.05, 0.002);
      int count = critical ? 5 : 3;
      double base = gameTime * (critical ? 0.12 : 0.075);
      for (int index = 0; index < count; index++) {
         double angle = base + index * Math.PI * 2.0 / count;
         level.sendParticles(ParticleTypes.SOUL, x + Math.cos(angle) * 0.45, y + Math.sin(angle * 0.5) * 0.12,
            z + Math.sin(angle) * 0.45, 1, 0.01, 0.02, 0.01, 0.001);
      }
      if (gameTime % (critical ? 20L : 100L) == 0L) level.sendParticles(ParticleTypes.SOUL, x, y, z, critical ? 18 : 10, 0.38, 0.3, 0.38, critical ? 0.025 : 0.012);
   }

   private static void spawnCollectionImplosion(ServerLevel level, BlockPos pos) {
      double cx = pos.getX() + 0.5, cy = pos.getY() + 0.85, cz = pos.getZ() + 0.5;
      for (int index = 0; index < 16; index++) {
         double angle = index * Math.PI * 2.0 / 16.0, x = cx + Math.cos(angle) * 0.9, z = cz + Math.sin(angle) * 0.9;
         level.sendParticles(ParticleTypes.PORTAL, x, cy, z, 0, cx - x, 0.05, cz - z, 0.22);
      }
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, cy, cz, 18, 0.2, 0.25, 0.2, 0.02);
      level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.35F);
   }

   private static void spawnExpirationEffect(ServerLevel level, BlockPos pos) {
      double x = pos.getX() + 0.5, y = pos.getY() + 0.85, z = pos.getZ() + 0.5;
      level.sendParticles(ParticleTypes.SOUL, x, y, z, 24, 0.45, 0.55, 0.45, 0.035);
      level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 18, 0.35, 0.35, 0.35, 0.02);
      level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.45F, 0.65F);
   }

   private static int decayPriority(ItemStack stack) {
      if (stack.getItem() instanceof ArmorItem) return 2;
      return isBuildingMaterial(stack.getItem()) ? 0 : 1;
   }

   private static boolean isBuildingMaterial(Item item) {
      return isCommonBlock(item) || isLog(item) || isPlank(item) || item == Blocks.SAND.asItem() || item == Blocks.RED_SAND.asItem()
         || item == Blocks.GRAVEL.asItem() || item == Blocks.SANDSTONE.asItem() || item == Blocks.GLASS.asItem()
         || item == Blocks.NETHERRACK.asItem() || item == Blocks.TERRACOTTA.asItem();
   }

   private static boolean isCommonBlock(Item item) {
      return item == Blocks.DIRT.asItem() || item == Blocks.GRASS_BLOCK.asItem() || item == Blocks.COBBLESTONE.asItem()
         || item == Blocks.STONE.asItem() || item == Blocks.ANDESITE.asItem() || item == Blocks.DIORITE.asItem()
         || item == Blocks.GRANITE.asItem() || item == Blocks.DEEPSLATE.asItem() || item == Blocks.COBBLED_DEEPSLATE.asItem()
         || item == Blocks.MOSS_BLOCK.asItem() || item == Blocks.CLAY.asItem();
   }

   private static boolean isLog(Item item) {
      return item == Blocks.OAK_LOG.asItem() || item == Blocks.BIRCH_LOG.asItem() || item == Blocks.SPRUCE_LOG.asItem()
         || item == Blocks.JUNGLE_LOG.asItem() || item == Blocks.ACACIA_LOG.asItem() || item == Blocks.DARK_OAK_LOG.asItem()
         || item == Blocks.MANGROVE_LOG.asItem() || item == Blocks.STRIPPED_OAK_LOG.asItem() || item == Blocks.STRIPPED_BIRCH_LOG.asItem()
         || item == Blocks.STRIPPED_SPRUCE_LOG.asItem() || item == Blocks.STRIPPED_JUNGLE_LOG.asItem()
         || item == Blocks.STRIPPED_ACACIA_LOG.asItem() || item == Blocks.STRIPPED_DARK_OAK_LOG.asItem()
         || item == Blocks.STRIPPED_MANGROVE_LOG.asItem();
   }

   private static boolean isPlank(Item item) {
      return item == Blocks.OAK_PLANKS.asItem() || item == Blocks.BIRCH_PLANKS.asItem() || item == Blocks.SPRUCE_PLANKS.asItem()
         || item == Blocks.JUNGLE_PLANKS.asItem() || item == Blocks.ACACIA_PLANKS.asItem() || item == Blocks.DARK_OAK_PLANKS.asItem()
         || item == Blocks.MANGROVE_PLANKS.asItem();
   }

   private static void dropOverflow(ServerLevel level, BlockPos remnantPos, ServerPlayer player, ItemStack stack) {
      if (stack.isEmpty()) return;
      ItemEntity item = new ItemEntity(level, player.getX(), player.getY() + 0.25, player.getZ(), stack.copy());
      item.setDeltaMovement(0.0, 0.08, 0.0);
      if (!level.addFreshEntity(item)) {
         ItemEntity fallback = new ItemEntity(level, remnantPos.getX() + 0.5, remnantPos.getY() + 0.5, remnantPos.getZ() + 0.5, stack.copy());
         fallback.setDeltaMovement(0.0, 0.08, 0.0);
         level.addFreshEntity(fallback);
      }
   }

   private static void sendCooldownMessage(ServerPlayer player, String message) {
      long gameTime = player.serverLevel().getGameTime();
      if (gameTime >= NEXT_NON_OWNER_MESSAGE_GAME_TIME.getOrDefault(player.getUUID(), 0L)) {
         player.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
         NEXT_NON_OWNER_MESSAGE_GAME_TIME.put(player.getUUID(), gameTime + MESSAGE_COOLDOWN_TICKS);
      }
   }

   private static int itemCount(List<ItemStack> items) {
      int count = 0;
      for (ItemStack stack : items) count += stack.getCount();
      return count;
   }

   private record TrackedRemnant(ServerLevel level, OneBlockSavedData.VoidRemnant remnant) {
   }
}
