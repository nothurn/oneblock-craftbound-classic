package com.craftbound.oneblock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
   private static final long AMBIENT_SOUND_COOLDOWN_TICKS = 160L;
   private static final long IDLE_PARTICLE_INTERVAL_TICKS = 60L;
   private static final long PULSE_INTERVAL_TICKS = 240L;
   private static final Vector3f REMNANT_DUST_COLOR = new Vector3f(0.32F, 0.1F, 0.48F);
   private static final Map<UUID, Long> NEXT_NON_OWNER_MESSAGE_GAME_TIME = new HashMap<>();
   private static final Map<UUID, Long> NEXT_AMBIENT_SOUND_GAME_TIME = new HashMap<>();
   private static final int DECAY_PRIORITY_COMMON = 0;
   private static final int DECAY_PRIORITY_TOOLS_AND_VALUABLES = 1;
   private static final int DECAY_PRIORITY_ARMOR = 2;
   private static final int MARKER_Y_OFFSET_ABOVE_ONE_BLOCK = 5;
   private static final int MIN_DEATH_DISTANCE_FROM_ONE_BLOCK = 35;
   private static final int DEBUG_SIMULATED_MIN_DISTANCE = 35;
   private static final int DEBUG_SIMULATED_MAX_DISTANCE = 50;

   private OneBlockRemnants() {
   }

   public static boolean captureVoidDeath(ServerPlayer player, LivingDropsEvent event) {
      ServerLevel level = player.serverLevel();
      OneBlockSavedData data = OneBlockSavedData.get(level);
      Optional<OneBlockSavedData.VoidRemnant> existing = data.getVoidRemnant(player.getUUID());
      List<ItemStack> storedItems = new ArrayList<>();
      existing.ifPresent(remnant -> storedItems.addAll(remnant.items()));

      for (ItemEntity drop : event.getDrops()) {
         ItemStack stack = drop.getItem();
         if (!stack.isEmpty()) {
            storedItems.add(stack.copy());
         }
      }

      if (storedItems.isEmpty()) {
         return false;
      }

      BlockPos deathPos = player.blockPosition();
      BlockPos markerPos = realDeathMarkerPos(data, deathPos, level.getRandom());
      data.setVoidRemnant(player.getUUID(), level.dimension().location().toString(), markerPos, storedItems, true, level.getGameTime());
      event.getDrops().clear();
      OneBlockPresentation.announceRemnantCreated(
         player, markerPos, data.getVoidRemnant(player.getUUID()).map(OneBlockSavedData.VoidRemnant::itemCount).orElse(0)
      );
      return true;
   }

   public static void tick(ServerLevel level, OneBlockSavedData data) {
      Map<UUID, OneBlockSavedData.VoidRemnant> remnants = data.getVoidRemnants();
      if (!remnants.isEmpty()) {
         long gameTime = level.getGameTime();

         for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : remnants.entrySet()) {
            UUID ownerId = entry.getKey();
            OneBlockSavedData.VoidRemnant remnant = entry.getValue();
            if (remnant.dimensionId().isEmpty() || level.dimension().location().toString().equals(remnant.dimensionId())) {
               BlockPos pos = remnant.pos();
               if (level.hasChunkAt(pos)) {
                  long age = gameTime - remnant.createdGameTime();
                  if (age % 60L == 0L) {
                     if (age % 240L == 0L) {
                        spawnPulseParticles(level, pos);
                     } else {
                        spawnIdleParticles(level, pos);
                     }
                  }

                  if (gameTime >= NEXT_AMBIENT_SOUND_GAME_TIME.getOrDefault(ownerId, 0L) && level.getRandom().nextDouble() < 0.08) {
                     playAmbientSound(level, pos);
                     NEXT_AMBIENT_SOUND_GAME_TIME.put(ownerId, gameTime + 160L);
                  }

                  if (!tickDecay(level, data, ownerId, remnant, gameTime)) {
                     checkNearbyPlayers(level, data, ownerId, remnant, pos);
                  }
               }
            }
         }
      }
   }

   public static boolean forceCreate(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      OneBlockSavedData data = OneBlockSavedData.get(level);
      Optional<OneBlockSavedData.VoidRemnant> existing = data.getVoidRemnant(player.getUUID());
      BlockPos markerPos = simulatedDeathMarkerPos(data, level.getRandom());
      List<ItemStack> items = new ArrayList<>();
      existing.ifPresent(remnant -> items.addAll(remnant.items()));
      items.add(new ItemStack(Items.BREAD, 1));
      items.add(new ItemStack(Items.BONE, 2));
      data.setVoidRemnant(player.getUUID(), level.dimension().location().toString(), markerPos, items, true, level.getGameTime());
      OneBlockPresentation.announceRemnantCreated(
         player, markerPos, data.getVoidRemnant(player.getUUID()).map(OneBlockSavedData.VoidRemnant::itemCount).orElse(0)
      );
      return true;
   }

   public static void clearForPlayer(ServerPlayer player) {
      OneBlockSavedData.get(player.serverLevel()).clearVoidRemnant(player.getUUID());
   }

   public static void clearAll(ServerLevel level, OneBlockSavedData data) {
      data.clearAllVoidRemnants();
      NEXT_NON_OWNER_MESSAGE_GAME_TIME.clear();
      NEXT_AMBIENT_SOUND_GAME_TIME.clear();
   }

   public static Optional<OneBlockSavedData.VoidRemnant> getPlayerRemnant(ServerPlayer player) {
      return OneBlockSavedData.get(player.serverLevel()).getVoidRemnant(player.getUUID());
   }

   private static int markerY(OneBlockSavedData data) {
      int oneBlockY = data.getOneBlockPos().<Integer>map(Vec3i::getY).orElse(OneBlockCore.DEFAULT_STARTER_CENTER.getY());
      return oneBlockY + 5;
   }

   private static BlockPos realDeathMarkerPos(OneBlockSavedData data, BlockPos deathPos, RandomSource random) {
      BlockPos oneBlockPos = data.getOneBlockPos().orElse(OneBlockCore.DEFAULT_STARTER_CENTER);
      double dx = deathPos.getX() - oneBlockPos.getX();
      double dz = deathPos.getZ() - oneBlockPos.getZ();
      double distance = Math.sqrt(dx * dx + dz * dz);
      int x;
      int z;
      if (distance >= 35.0) {
         x = deathPos.getX();
         z = deathPos.getZ();
      } else if (distance < 1.0E-6) {
         double angle = random.nextDouble() * Math.PI * 2.0;
         x = oneBlockPos.getX() + (int)Math.round(Math.cos(angle) * 35.0);
         z = oneBlockPos.getZ() + (int)Math.round(Math.sin(angle) * 35.0);
      } else {
         double scale = 35.0 / distance;
         x = oneBlockPos.getX() + (int)Math.round(dx * scale);
         z = oneBlockPos.getZ() + (int)Math.round(dz * scale);
      }

      return new BlockPos(x, markerY(data), z);
   }

   private static BlockPos simulatedDeathMarkerPos(OneBlockSavedData data, RandomSource random) {
      BlockPos oneBlockPos = data.getOneBlockPos().orElse(OneBlockCore.DEFAULT_STARTER_CENTER);
      double angle = random.nextDouble() * Math.PI * 2.0;
      double distance = 35.0 + random.nextDouble() * 15.0;
      int x = oneBlockPos.getX() + (int)Math.round(Math.cos(angle) * distance);
      int z = oneBlockPos.getZ() + (int)Math.round(Math.sin(angle) * distance);
      return new BlockPos(x, markerY(data), z);
   }

   private static void checkNearbyPlayers(ServerLevel level, OneBlockSavedData data, UUID ownerId, OneBlockSavedData.VoidRemnant remnant, BlockPos pos) {
      for (ServerPlayer player : level.players()) {
         double distance = player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5);
         if (!(distance > 4.0)) {
            if (player.getUUID().equals(ownerId)) {
               recover(level, data, player, remnant);
            } else {
               sendCooldownMessage(player, NEXT_NON_OWNER_MESSAGE_GAME_TIME, "This soul remnant is not yours.", ChatFormatting.AQUA);
            }
         }
      }
   }

   private static void recover(ServerLevel level, OneBlockSavedData data, ServerPlayer player, OneBlockSavedData.VoidRemnant remnant) {
      if (!data.getVoidRemnant(player.getUUID()).isEmpty()) {
         for (ItemStack stack : remnant.items()) {
            ItemStack copy = stack.copy();
            if (!player.getInventory().add(copy) || !copy.isEmpty()) {
               dropOverflow(level, remnant.pos(), player, copy);
            }
         }

         int recoveredCount = remnant.itemCount();
         data.clearVoidRemnant(player.getUUID());
         OneBlockPresentation.announceRemnantRecovered(player, recoveredCount);
      }
   }

   private static boolean tickDecay(ServerLevel level, OneBlockSavedData data, UUID ownerId, OneBlockSavedData.VoidRemnant remnant, long gameTime) {
      long age = gameTime - remnant.createdGameTime();
      int stage = remnant.decayStage();
      if (stage < 3 && age >= (Long)OneBlockConfig.REMNANT_SETTINGS.decayStage3Ticks.get()) {
         expire(level, data, ownerId, remnant);
         return true;
      }

      if (stage < 2 && age >= (Long)OneBlockConfig.REMNANT_SETTINGS.decayStage2Ticks.get()) {
         applyDecayStage(level, data, ownerId, remnant, 2, 1, "Tools and valuables have decayed away.");
      } else if (stage < 1 && age >= (Long)OneBlockConfig.REMNANT_SETTINGS.decayStage1Ticks.get()) {
         applyDecayStage(level, data, ownerId, remnant, 1, 0, "Common materials have decayed away.");
      }

      return false;
   }

   private static void applyDecayStage(
      ServerLevel level,
      OneBlockSavedData data,
      UUID ownerId,
      OneBlockSavedData.VoidRemnant remnant,
      int stage,
      int maxPriorityToRemove,
      String stageDescription
   ) {
      List<ItemStack> remaining = new ArrayList<>();
      boolean removedAnything = false;

      for (ItemStack stack : remnant.items()) {
         if (decayPriority(stack) <= maxPriorityToRemove) {
            removedAnything = true;
         } else {
            remaining.add(stack);
         }
      }

      data.updateVoidRemnantDecay(ownerId, remaining, stage);
      if (removedAnything) {
         ServerPlayer player = level.getServer().getPlayerList().getPlayer(ownerId);
         if (player != null) {
            OneBlockPresentation.announceRemnantDecayStage(player, stage, stageDescription);
         }
      }
   }

   private static void expire(ServerLevel level, OneBlockSavedData data, UUID ownerId, OneBlockSavedData.VoidRemnant remnant) {
      data.clearVoidRemnant(ownerId);
      ServerPlayer player = level.getServer().getPlayerList().getPlayer(ownerId);
      if (player != null) {
         OneBlockPresentation.announceRemnantExpired(player);
      }
   }

   private static int decayPriority(ItemStack stack) {
      Item item = stack.getItem();
      if (item instanceof ArmorItem) {
         return 2;
      } else {
         return isBuildingMaterial(item) ? 0 : 1;
      }
   }

   private static boolean isBuildingMaterial(Item item) {
      return isCommonBlock(item)
         || isLog(item)
         || isPlank(item)
         || item == Blocks.SAND.asItem()
         || item == Blocks.RED_SAND.asItem()
         || item == Blocks.GRAVEL.asItem()
         || item == Blocks.SANDSTONE.asItem()
         || item == Blocks.GLASS.asItem()
         || item == Blocks.NETHERRACK.asItem()
         || item == Blocks.TERRACOTTA.asItem();
   }

   private static boolean isCommonBlock(Item item) {
      return item == Blocks.DIRT.asItem()
         || item == Blocks.GRASS_BLOCK.asItem()
         || item == Blocks.COBBLESTONE.asItem()
         || item == Blocks.STONE.asItem()
         || item == Blocks.ANDESITE.asItem()
         || item == Blocks.DIORITE.asItem()
         || item == Blocks.GRANITE.asItem()
         || item == Blocks.DEEPSLATE.asItem()
         || item == Blocks.COBBLED_DEEPSLATE.asItem()
         || item == Blocks.MOSS_BLOCK.asItem()
         || item == Blocks.CLAY.asItem();
   }

   private static boolean isLog(Item item) {
      return item == Blocks.OAK_LOG.asItem()
         || item == Blocks.BIRCH_LOG.asItem()
         || item == Blocks.SPRUCE_LOG.asItem()
         || item == Blocks.JUNGLE_LOG.asItem()
         || item == Blocks.ACACIA_LOG.asItem()
         || item == Blocks.DARK_OAK_LOG.asItem()
         || item == Blocks.MANGROVE_LOG.asItem()
         || item == Blocks.CHERRY_LOG.asItem()
         || item == Blocks.STRIPPED_OAK_LOG.asItem()
         || item == Blocks.STRIPPED_BIRCH_LOG.asItem()
         || item == Blocks.STRIPPED_SPRUCE_LOG.asItem()
         || item == Blocks.STRIPPED_JUNGLE_LOG.asItem()
         || item == Blocks.STRIPPED_ACACIA_LOG.asItem()
         || item == Blocks.STRIPPED_DARK_OAK_LOG.asItem()
         || item == Blocks.STRIPPED_MANGROVE_LOG.asItem()
         || item == Blocks.STRIPPED_CHERRY_LOG.asItem();
   }

   private static boolean isPlank(Item item) {
      return item == Blocks.OAK_PLANKS.asItem()
         || item == Blocks.BIRCH_PLANKS.asItem()
         || item == Blocks.SPRUCE_PLANKS.asItem()
         || item == Blocks.JUNGLE_PLANKS.asItem()
         || item == Blocks.ACACIA_PLANKS.asItem()
         || item == Blocks.DARK_OAK_PLANKS.asItem()
         || item == Blocks.MANGROVE_PLANKS.asItem()
         || item == Blocks.CHERRY_PLANKS.asItem()
         || item == Blocks.BAMBOO_PLANKS.asItem();
   }

   private static void dropOverflow(ServerLevel level, BlockPos remnantPos, ServerPlayer player, ItemStack stack) {
      if (!stack.isEmpty()) {
         ItemEntity item = new ItemEntity(level, player.getX(), player.getY() + 0.25, player.getZ(), stack.copy());
         item.setDeltaMovement(0.0, 0.08, 0.0);
         if (!level.addFreshEntity(item)) {
            ItemEntity fallback = new ItemEntity(level, remnantPos.getX() + 0.5, remnantPos.getY() + 0.5, remnantPos.getZ() + 0.5, stack.copy());
            fallback.setDeltaMovement(0.0, 0.08, 0.0);
            level.addFreshEntity(fallback);
         }
      }
   }

   private static void sendCooldownMessage(ServerPlayer player, Map<UUID, Long> cooldowns, String message, ChatFormatting color) {
      long gameTime = player.serverLevel().getGameTime();
      if (gameTime >= cooldowns.getOrDefault(player.getUUID(), 0L)) {
         player.sendSystemMessage(Component.literal(message).withStyle(new ChatFormatting[]{color, ChatFormatting.ITALIC}));
         cooldowns.put(player.getUUID(), gameTime + 100L);
      }
   }

   private static void spawnIdleParticles(ServerLevel level, BlockPos pos) {
      double x = pos.getX() + 0.5;
      double y = pos.getY() + 0.85;
      double z = pos.getZ() + 0.5;
      level.sendParticles(new DustParticleOptions(REMNANT_DUST_COLOR, 1.8F), x, y, z, 20, 0.4, 0.5, 0.4, 0.01);
      level.sendParticles(ParticleTypes.SOUL, x, y, z, 14, 0.35, 0.45, 0.35, 0.006);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.15, z, 6, 0.2, 0.25, 0.2, 0.004);
   }

   private static void spawnPulseParticles(ServerLevel level, BlockPos pos) {
      double x = pos.getX() + 0.5;
      double y = pos.getY() + 0.85;
      double z = pos.getZ() + 0.5;
      level.sendParticles(new DustParticleOptions(REMNANT_DUST_COLOR, 3.2F), x, y, z, 45, 0.55, 0.7, 0.55, 0.016);
      level.sendParticles(ParticleTypes.SOUL, x, y, z, 26, 0.5, 0.6, 0.5, 0.01);
      level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.2, z, 10, 0.3, 0.35, 0.3, 0.006);
   }

   private static void playAmbientSound(ServerLevel level, BlockPos pos) {
      level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.18F, 0.8F);
   }
}
