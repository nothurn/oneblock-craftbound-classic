package com.craftbound.oneblock;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

public final class OneBlockCore {
   public static final BlockPos DEFAULT_STARTER_CENTER = new BlockPos(0, 100, 0);
   private static final ResourceLocation THE_VOID_BIOME = ResourceLocation.withDefaultNamespace("the_void");
   private static final BlockState FALLBACK_STATE = Blocks.DIRT.defaultBlockState();
   public static final int MAX_STARTER_CRAFTING_TABLES = 2;
   public static final int THEMED_CHEST_TYPE_COUNT = OneBlockCore.ThemedChestType.values().length;
   private static final int CLEAR_RADIUS = 3;
   private static final int CLEAR_BELOW = 1;
   private static final int CLEAR_ABOVE = 3;
   private static final double ITEM_RECOVERY_HORIZONTAL_RADIUS = 2.0;
   private static final double ITEM_RECOVERY_BELOW = 6.0;
   private static final double ITEM_RECOVERY_ABOVE = 3.0;
   private static final float SPAWN_ANGLE = 180.0F;
   private static final Map<ResourceKey<Level>, Long> NEXT_POST_BREAK_EVENT_GAME_TIME = new HashMap<>();
   private static final Map<ResourceKey<Level>, Long> NEXT_MONSTER_WAVE_GAME_TIME = new HashMap<>();
   private static final Map<ResourceKey<Level>, OneBlockCore.PendingMonsterWave> PENDING_MONSTER_WAVES = new HashMap<>();
   private static final Map<ResourceKey<Level>, String> LAST_POST_BREAK_EVENT_TYPE = new HashMap<>();
   private static final Map<ResourceKey<Level>, Long> NEXT_PASSIVE_ANIMAL_BLOCK_COUNT = new HashMap<>();
   private static final Map<ResourceKey<Level>, OneBlockCore.PendingMeteorImpact> PENDING_METEOR_IMPACTS = new HashMap<>();
   private static final Set<UUID> TRACKED_MINIBOSSES = new HashSet<>();
   private static final OneBlockPhase.LootEntry[] FARMING_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.WHEAT_SEEDS, 2, 5),
      OneBlockPhase.loot(Items.CARROT, 1, 3),
      OneBlockPhase.loot(Items.POTATO, 1, 3),
      OneBlockPhase.loot(Items.BONE_MEAL, 2, 4),
      OneBlockPhase.loot(Items.BREAD, 1, 2),
      OneBlockPhase.loot(Blocks.DIRT.asItem(), 4, 8)
   };
   private static final OneBlockPhase.LootEntry[] BUILDING_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Blocks.MOSS_BLOCK.asItem(), 4, 8),
      OneBlockPhase.loot(Blocks.BRICKS.asItem(), 4, 8),
      OneBlockPhase.loot(Blocks.GLASS.asItem(), 6, 10),
      OneBlockPhase.loot(Blocks.COBBLESTONE.asItem(), 4, 10),
      OneBlockPhase.loot(Blocks.DIRT.asItem(), 6, 12),
      OneBlockPhase.loot(Items.TORCH, 3, 8)
   };
   private static final OneBlockPhase.LootEntry[] MINING_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.COAL, 3, 8),
      OneBlockPhase.loot(Items.TORCH, 8, 18),
      OneBlockPhase.loot(Items.RAW_COPPER, 2, 6),
      OneBlockPhase.loot(Items.RAW_IRON, 1, 4),
      OneBlockPhase.loot(Items.IRON_NUGGET, 4, 10),
      OneBlockPhase.loot(Items.STONE_PICKAXE, 1, 1)
   };
   private static final OneBlockPhase.LootEntry[] COMBAT_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.ARROW, 8, 20),
      OneBlockPhase.loot(Items.BREAD, 2, 5),
      OneBlockPhase.loot(Items.GOLDEN_CARROT, 1, 2),
      OneBlockPhase.loot(Items.IRON_NUGGET, 4, 12),
      OneBlockPhase.loot(Items.SHIELD, 1, 1),
      OneBlockPhase.loot(Items.BOW, 1, 1)
   };
   private static final OneBlockPhase.LootEntry[] MOB_DROP_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.BONE, 2, 8),
      OneBlockPhase.loot(Items.STRING, 2, 8),
      OneBlockPhase.loot(Items.ROTTEN_FLESH, 3, 10),
      OneBlockPhase.loot(Items.SPIDER_EYE, 1, 3),
      OneBlockPhase.loot(Items.GUNPOWDER, 1, 4),
      OneBlockPhase.loot(Items.ARROW, 6, 18)
   };
   private static final OneBlockPhase.LootEntry[] NETHER_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.GOLD_NUGGET, 6, 18),
      OneBlockPhase.loot(Items.GOLD_INGOT, 1, 4),
      OneBlockPhase.loot(Items.QUARTZ, 4, 12),
      OneBlockPhase.loot(Items.GLOWSTONE_DUST, 3, 8),
      OneBlockPhase.loot(Items.MAGMA_CREAM, 1, 3),
      OneBlockPhase.loot(Blocks.BLACKSTONE.asItem(), 8, 18)
   };
   private static final OneBlockPhase.LootEntry[] END_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.ENDER_PEARL, 1, 4),
      OneBlockPhase.loot(Items.CHORUS_FRUIT, 3, 8),
      OneBlockPhase.loot(Items.AMETHYST_SHARD, 3, 8),
      OneBlockPhase.loot(Items.ARROW, 8, 24),
      OneBlockPhase.loot(Blocks.END_STONE.asItem(), 8, 20),
      OneBlockPhase.loot(Blocks.END_ROD.asItem(), 1, 3),
      OneBlockPhase.loot(Blocks.PURPUR_PILLAR.asItem(), 4, 10)
   };
   private static final OneBlockPhase.LootEntry[] ENDGAME_RESOURCE_CHEST_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.DIAMOND, 1, 2),
      OneBlockPhase.loot(Items.EMERALD, 1, 4),
      OneBlockPhase.loot(Items.EXPERIENCE_BOTTLE, 3, 8),
      OneBlockPhase.loot(Items.GOLD_INGOT, 2, 6),
      OneBlockPhase.loot(Items.ANCIENT_DEBRIS, 1, 1),
      OneBlockPhase.loot(Items.LAPIS_LAZULI, 4, 10)
   };
   private static final OneBlockPhase.LootEntry[] DEEP_MINING_CACHE_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.COAL, 4, 10),
      OneBlockPhase.loot(Items.DIAMOND, 1, 1),
      OneBlockPhase.loot(Items.RAW_IRON, 2, 5),
      OneBlockPhase.loot(Items.IRON_INGOT, 1, 3),
      OneBlockPhase.loot(Items.REDSTONE, 4, 10),
      OneBlockPhase.loot(Items.LAPIS_LAZULI, 3, 8)
   };
   private static final long VOID_RIFT_TICK_INTERVAL = 4L;
   private static final long VOID_RIFT_SILENCE_TICKS = 10L;
   private static final float ELITE_ZOMBIE_EQUIPMENT_DROP_CHANCE = 0.15F;
   private static final OneBlockPhase.LootEntry[] METEOR_LOOT = new OneBlockPhase.LootEntry[]{
      OneBlockPhase.loot(Items.DIAMOND, 1, 2),
      OneBlockPhase.loot(Items.EMERALD, 1, 3),
      OneBlockPhase.loot(Items.ANCIENT_DEBRIS, 1, 1),
      OneBlockPhase.loot(Items.NETHERITE_SCRAP, 1, 1),
      OneBlockPhase.loot(Items.ENCHANTED_GOLDEN_APPLE, 1, 1),
      OneBlockPhase.loot(Items.EXPERIENCE_BOTTLE, 4, 8),
      OneBlockPhase.loot(Items.TOTEM_OF_UNDYING, 1, 1)
   };
   private static final int[][] ENTITY_SPAWN_OFFSETS = new int[][]{
      {2, 1, 0}, {-2, 1, 0}, {0, 1, 2}, {0, 1, -2}, {1, 1, 1}, {-1, 1, 1}, {1, 1, -1}, {-1, 1, -1}
   };
   private static final int[][] MONSTER_WAVE_SPAWN_OFFSETS = new int[][]{
      {4, 1, 0}, {-4, 1, 0}, {0, 1, 4}, {0, 1, -4}, {3, 1, 3}, {-3, 1, 3}, {3, 1, -3}, {-3, 1, -3}, {5, 1, 0}, {-5, 1, 0}, {0, 1, 5}, {0, 1, -5}
   };
   private static final int[][] TRADER_SPAWN_OFFSETS = new int[][]{
      {0, 1, 0}, {1, 1, 0}, {-1, 1, 0}, {0, 1, 1}, {0, 1, -1}, {1, 1, 1}, {-1, 1, 1}, {1, 1, -1}, {-1, 1, -1}
   };
   private static final double CHEST_TOP_OFFSET = 0.875;

   private OneBlockCore() {
   }

   public static boolean generateNextOneBlock(ServerLevel level, BlockPos pos, BlockState oldState, Player player, OneBlockSavedData data) {
      if (oldState.isAir()) {
         return false;
      }

      if (data.isRewardChestActive()) {
         if (oldState.is(Blocks.CHEST)) {
            return clearRewardChestAndResume(level, pos, data, player);
         }

         data.clearRewardChest();
      }

      long previousGeneratedCount = data.getGeneratedCount();
      long nextGeneratedCount = previousGeneratedCount + 1L;
      OneBlockPhase previousPhase = OneBlockPhase.forCount(previousGeneratedCount);
      OneBlockPhase phase = OneBlockPhase.forCount(nextGeneratedCount);
      Optional<OneBlockMilestone> milestone = OneBlockMilestone.at(nextGeneratedCount).filter(value -> !data.hasGrantedMilestone(value.threshold()));
      dropOldBlock(level, pos, oldState, player);
      recoverNearbyItems(level, pos);
      clearCreativeChestContents(level, pos, player);
      if (!placeNextBlock(level, pos, phase, milestone, nextGeneratedCount, player)) {
         return false;
      }

      if (player instanceof ServerPlayer breakingPlayer) {
         breakingPlayer.connection.send(new ClientboundBlockUpdatePacket(pos, level.getBlockState(pos)));
      }

      boolean rewardChestPlaced = level.getBlockState(pos).is(Blocks.CHEST);
      if (rewardChestPlaced && player instanceof ServerPlayer chestPlayer) {
         repositionPlayerOntoChest(chestPlayer, pos);
      }

      milestone.ifPresent(value -> data.markMilestoneGranted(value.threshold()));
      recoverNearbyItems(level, pos);
      data.incrementGeneratedCount();
      if (rewardChestPlaced) {
         data.beginRewardChest(nextGeneratedCount);
      } else {
         data.clearRewardChest();
      }

      if (player instanceof ServerPlayer serverPlayer) {
         OneBlockAdvancements.awardGeneratedCount(serverPlayer, nextGeneratedCount);
         OneBlockAchievements.onBlockGenerated(serverPlayer, data, nextGeneratedCount);
         tryTriggerMinibossEncounter(level, pos, phase, nextGeneratedCount, serverPlayer);
         if (previousPhase != phase) {
            OneBlockPresentation.announcePhaseTransition(serverPlayer, phase, pos);
            OneBlockAchievements.onPhaseReached(serverPlayer, data, phase);
            OneBlockRecipes.onPhaseReached(serverPlayer, phase);
         }

         milestone.ifPresent(value -> OneBlockPresentation.announceMilestoneReward(serverPlayer, value, pos));
         milestone.ifPresent(value -> OneBlockPerks.onMilestoneGranted(serverPlayer, data, value));
         boolean specialRewardThisBreak = milestone.isPresent() || rewardChestPlaced;
         boolean postBreakEventTriggered = false;
         if (!specialRewardThisBreak) {
            postBreakEventTriggered = tryStartPostBreakEvent(level, pos, phase, serverPlayer);
         }

         if (!specialRewardThisBreak && !postBreakEventTriggered) {
            trySpawnPhaseEntity(level, pos, phase, nextGeneratedCount, serverPlayer);
         }
      }

      return true;
   }

   public static void tickMonsterWaves(ServerLevel level) {
      OneBlockCore.PendingMonsterWave pendingWave = PENDING_MONSTER_WAVES.get(level.dimension());
      if (pendingWave != null && level.getGameTime() >= pendingWave.spawnGameTime()) {
         PENDING_MONSTER_WAVES.remove(level.dimension());
         ServerPlayer player = level.getServer().getPlayerList().getPlayer(pendingWave.playerId());
         if (player != null && player.serverLevel() == level) {
            int spawnedCount = spawnMonsterWave(level, pendingWave.centerPos(), pendingWave.phase(), pendingWave.mobCount());
            if (spawnedCount > 0) {
               OneBlockPresentation.announceMonsterWaveSpawn(player, pendingWave.centerPos());
            }
         }
      }
   }

   public static void tickMeteorImpacts(ServerLevel level) {
      OneBlockCore.PendingMeteorImpact pending = PENDING_METEOR_IMPACTS.get(level.dimension());
      if (pending != null) {
         long gameTime = level.getGameTime();
         if (gameTime < pending.impactGameTime()) {
            updateVoidRiftWarning(level, pending, gameTime);
         } else {
            PENDING_METEOR_IMPACTS.remove(level.dimension());
            ServerPlayer player = level.getServer().getPlayerList().getPlayer(pending.playerId());
            if (player != null && player.serverLevel() == level) {
               deliverRewardSafely(level, pending.pos(), player, METEOR_LOOT, false);
               OneBlockPresentation.announceMeteorImpact(player, pending.pos());
            }
         }
      }
   }

   private static void updateVoidRiftWarning(ServerLevel level, OneBlockCore.PendingMeteorImpact pending, long gameTime) {
      long remainingTicks = pending.impactGameTime() - gameTime;
      if (remainingTicks > 10L && gameTime % 4L == 0L) {
         ServerPlayer player = level.getServer().getPlayerList().getPlayer(pending.playerId());
         if (player != null && player.serverLevel() == level && OneBlockPlayerPreferences.particlesEnabled(player)) {
            long totalTicks = pending.impactGameTime() - pending.startGameTime();
            double progress = totalTicks <= 0L ? 1.0 : Mth.clamp((double)(gameTime - pending.startGameTime()) / totalTicks, 0.0, 1.0);
            BlockPos pos = pending.pos();
            int portalCount = 2 + (int)Math.round(progress * 6.0);
            int reversePortalCount = 1 + (int)Math.round(progress * 4.0);
            double spread = 0.2 + progress * 0.4;
            level.sendParticles(
               player, ParticleTypes.PORTAL, false, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, portalCount, spread, spread * 0.6, spread, 0.02
            );
            level.sendParticles(
               player,
               ParticleTypes.REVERSE_PORTAL,
               false,
               pos.getX() + 0.5,
               pos.getY() + 1.5,
               pos.getZ() + 0.5,
               reversePortalCount,
               spread * 0.5,
               spread * 0.3,
               spread * 0.5,
               0.01
            );
         }
      }
   }

   public static OneBlockCore.EventDebugInfo getEventDebugInfo(ServerLevel level, long generatedCount) {
      OneBlockPhase phase = OneBlockPhase.forCount(generatedCount);
      long gameTime = level.getGameTime();
      long eventCooldownTicks = Math.max(0L, NEXT_POST_BREAK_EVENT_GAME_TIME.getOrDefault(level.dimension(), 0L) - gameTime);
      long waveCooldownTicks = Math.max(0L, NEXT_MONSTER_WAVE_GAME_TIME.getOrDefault(level.dimension(), 0L) - gameTime);
      return new OneBlockCore.EventDebugInfo(
         phase,
         eventCooldownTicks == 0L,
         eventCooldownTicks,
         waveCooldownTicks,
         LAST_POST_BREAK_EVENT_TYPE.getOrDefault(level.dimension(), "none"),
         allowsMonsterWaves(phase)
      );
   }

   public static boolean forceChest(ServerLevel level, OneBlockSavedData data) {
      Optional<BlockPos> oneBlockPos = data.getOneBlockPos();
      if (oneBlockPos.isEmpty()) {
         return false;
      }

      OneBlockPhase phase = OneBlockPhase.forCount(data.getGeneratedCount());
      boolean placed = placeChest(level, oneBlockPos.get(), phase.lootEntries(), false);
      if (placed) {
         data.beginRewardChest(data.getGeneratedCount());
      }

      return placed;
   }

   public static BlockState getSafeRandomState(ServerLevel level, BlockPos pos, RandomSource random, OneBlockPhase phase) {
      Block[] blocks = phase.blocks();

      for (int attempts = 0; attempts < blocks.length; attempts++) {
         Block candidate = blocks[random.nextInt(blocks.length)];
         if (!isStarterCraftingTableCapped(level, phase, candidate)) {
            BlockState state = getDefaultActiveState(candidate);
            if (isSafeActiveState(level, pos, state)) {
               return onActiveStateChosen(level, phase, candidate, state);
            }
         }
      }

      for (Block block : blocks) {
         if (!isStarterCraftingTableCapped(level, phase, block)) {
            BlockState state = getDefaultActiveState(block);
            if (isSafeActiveState(level, pos, state)) {
               return onActiveStateChosen(level, phase, block, state);
            }
         }
      }

      return FALLBACK_STATE;
   }

   private static boolean isStarterCraftingTableCapped(ServerLevel level, OneBlockPhase phase, Block block) {
      return phase == OneBlockPhase.STARTER && block == Blocks.CRAFTING_TABLE && OneBlockSavedData.get(level).getCraftingTablesGranted() >= 2;
   }

   private static BlockState onActiveStateChosen(ServerLevel level, OneBlockPhase phase, Block block, BlockState state) {
      if (phase == OneBlockPhase.STARTER && block == Blocks.CRAFTING_TABLE) {
         OneBlockSavedData.get(level).incrementCraftingTablesGranted();
      }

      return state;
   }

   public static boolean ensureSafeActiveBlock(ServerLevel level, BlockPos pos) {
      BlockState currentState = level.getBlockState(pos);
      if (isSafeActiveState(level, pos, currentState)) {
         return false;
      }

      level.setBlockAndUpdate(pos, FALLBACK_STATE);
      return true;
   }

   public static BlockPos getManualStarterCenter(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      int y = Math.min(level.getMaxBuildHeight() - 16, Math.max(level.getMinBuildHeight() + 80, player.getBlockY() + 16));
      return new BlockPos(player.getBlockX(), y, player.getBlockZ());
   }

   public static OneBlockCore.SetupResult createStarterOneBlock(ServerLevel level, BlockPos center) {
      clearStarterSpace(level, center);
      level.setBlockAndUpdate(center, Blocks.GRASS_BLOCK.defaultBlockState());
      OneBlockSavedData data = OneBlockSavedData.get(level);
      data.setOneBlockPos(center);
      data.resetGeneratedCount();
      BlockPos spawnPos = center.above();
      level.setDefaultSpawnPos(spawnPos, 180.0F);
      return new OneBlockCore.SetupResult(level, center, spawnPos);
   }

   public static void movePlayerToSetup(ServerPlayer player, OneBlockCore.SetupResult setup) {
      player.setRespawnPosition(setup.level().dimension(), setup.spawnPos(), 180.0F, true, false);
      player.teleportTo(setup.level(), setup.spawnPos().getX() + 0.5, setup.spawnPos().getY(), setup.spawnPos().getZ() + 0.5, Set.of(), 180.0F, 0.0F);
   }

   public static boolean isCraftboundVoidWorld(ServerLevel level) {
      ChunkGenerator generator = level.getChunkSource().getGenerator();
      if (generator instanceof FlatLevelSource flatLevelSource && flatLevelSource.settings().getLayersInfo().isEmpty()) {
         Set<Holder<Biome>> possibleBiomes = generator.getBiomeSource().possibleBiomes();
         return !possibleBiomes.isEmpty() && possibleBiomes.stream().allMatch(biome -> biome.is(THE_VOID_BIOME));
      } else {
         return false;
      }
   }

   public static void recoverNearbyItems(ServerLevel level, BlockPos oneBlockPos) {
      AABB recoveryArea = new AABB(
         oneBlockPos.getX() + 0.5 - 2.0,
         oneBlockPos.getY() - 6.0,
         oneBlockPos.getZ() + 0.5 - 2.0,
         oneBlockPos.getX() + 0.5 + 2.0,
         oneBlockPos.getY() + 3.0,
         oneBlockPos.getZ() + 0.5 + 2.0
      );

      for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, recoveryArea, itemx -> !itemx.isRemoved())) {
         item.setPos(oneBlockPos.getX() + 0.5, oneBlockPos.getY() + 1.2, oneBlockPos.getZ() + 0.5);
         item.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   public static void spawnOneBlockParticles(ServerLevel level, BlockPos oneBlockPos, OneBlockSavedData data) {
      OneBlockAura aura = OneBlockAura.resolveSelected(data);

      for (ServerPlayer player : level.players()) {
         if (OneBlockPlayerPreferences.particlesEnabled(player)) {
            level.sendParticles(
               player,
               aura.particleType(),
               false,
               oneBlockPos.getX() + 0.5,
               oneBlockPos.getY() + aura.yOffset(),
               oneBlockPos.getZ() + 0.5,
               aura.count(),
               aura.xSpread(),
               aura.ySpread(),
               aura.zSpread(),
               aura.speed()
            );
         }
      }
   }

   private static void dropOldBlock(ServerLevel level, BlockPos pos, BlockState oldState, Player player) {
      if (!player.isCreative()) {
         BlockEntity blockEntity = level.getBlockEntity(pos);
         oldState.getBlock().playerDestroy(level, player, pos, oldState, blockEntity, player.getMainHandItem());
      }
   }

   private static void clearCreativeChestContents(ServerLevel level, BlockPos pos, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
         chest.clearContent();
         chest.setChanged();
      }
   }

   private static void repositionPlayerOntoChest(ServerPlayer player, BlockPos pos) {
      player.teleportTo(player.serverLevel(), pos.getX() + 0.5, pos.getY() + 0.875, pos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot());
   }

   private static void repositionPlayerOffChest(ServerPlayer player, BlockPos pos) {
      player.teleportTo(player.serverLevel(), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, Set.of(), player.getYRot(), player.getXRot());
   }

   private static boolean clearRewardChestAndResume(ServerLevel level, BlockPos pos, OneBlockSavedData data, Player player) {
      if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
         chest.clearContent();
         chest.setChanged();
      }

      OneBlockPhase phase = OneBlockPhase.forCount(data.getGeneratedCount());
      boolean restored = level.setBlockAndUpdate(pos, getSafeRandomState(level, pos, level.getRandom(), phase));
      if (restored) {
         data.clearRewardChest();
         recoverNearbyItems(level, pos);
         if (player instanceof ServerPlayer breakingPlayer) {
            breakingPlayer.connection.send(new ClientboundBlockUpdatePacket(pos, level.getBlockState(pos)));
            repositionPlayerOffChest(breakingPlayer, pos);
         }
      }

      return restored;
   }

   private static boolean placeNextBlock(
      ServerLevel level, BlockPos pos, OneBlockPhase phase, Optional<OneBlockMilestone> milestone, long generatedCount, Player player
   ) {
      if (milestone.isPresent()) {
         return placeRewardChestOrFallback(level, pos, milestone.get().lootEntries(), true, player, phase);
      } else {
         return canPlaceRandomThemedChest(generatedCount)
               && level.getRandom().nextDouble()
                  < OneBlockConfig.EVENT_CHANCES.chestChance.get() * OneBlockPerks.chanceMultiplier(OneBlockSavedData.get(level))
            ? placeThemedChest(level, pos, phase, generatedCount, player)
            : level.setBlockAndUpdate(pos, getSafeRandomState(level, pos, level.getRandom(), phase));
      }
   }

   private static boolean canPlaceRandomThemedChest(long generatedCount) {
      return generatedCount >= (Long)OneBlockConfig.BLOCK_COUNT_GATES.minRandomRewardChestCount.get();
   }

   private static boolean placeThemedChest(ServerLevel level, BlockPos pos, OneBlockPhase phase, long generatedCount, Player player) {
      OneBlockCore.ThemedChestType theme = chooseThemedChestType(level.getRandom(), phase, generatedCount);
      boolean placed = placeRewardChestOrFallback(level, pos, lootForTheme(theme), false, player, phase);
      if (placed && player instanceof ServerPlayer serverPlayer) {
         OneBlockPresentation.announceSupplyChestEvent(serverPlayer, pos, theme.displayName());
         trackThemedChestPlacement(level, pos, theme, serverPlayer);
      }

      return placed;
   }

   private static void trackThemedChestPlacement(ServerLevel level, BlockPos pos, OneBlockCore.ThemedChestType theme, ServerPlayer player) {
      OneBlockSavedData data = OneBlockSavedData.get(level);
      if (level.getBlockState(pos).is(Blocks.CHEST) && level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
         data.setActiveRewardChestTheme(theme.name(), totalChestItemCount(chest));
      } else {
         OneBlockAchievements.onThemedChestObtained(player, data, theme.name());
      }
   }

   private static int totalChestItemCount(ChestBlockEntity chest) {
      int total = 0;

      for (int slot = 0; slot < chest.getContainerSize(); slot++) {
         total += chest.getItem(slot).getCount();
      }

      return total;
   }

   private static boolean placeChest(ServerLevel level, BlockPos pos, OneBlockPhase.LootEntry[] lootEntries, boolean includeAllLoot) {
      if (!level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState())) {
         return false;
      }

      if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
         if (includeAllLoot) {
            fillChestWithAll(level.getRandom(), chest, lootEntries);
         } else {
            fillChest(level.getRandom(), chest, lootEntries);
         }
      }

      return true;
   }

   private static boolean placeRewardChestOrFallback(
      ServerLevel level, BlockPos pos, OneBlockPhase.LootEntry[] lootEntries, boolean includeAllLoot, Player player, OneBlockPhase fallbackPhase
   ) {
      if (placeChest(level, pos, lootEntries, includeAllLoot)) {
         return true;
      }

      deliverRewardSafely(level, pos, player, lootEntries, includeAllLoot);
      return level.setBlockAndUpdate(pos, getSafeRandomState(level, pos, level.getRandom(), fallbackPhase));
   }

   private static void deliverRewardSafely(ServerLevel level, BlockPos pos, Player player, OneBlockPhase.LootEntry[] lootEntries, boolean includeAllLoot) {
      for (ItemStack stack : createRewardStacks(level.getRandom(), lootEntries, includeAllLoot)) {
         if (!stack.isEmpty() && (player == null || !player.getInventory().add(stack.copy()))) {
            ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, stack.copy());
            item.setDeltaMovement(0.0, 0.08, 0.0);
            level.addFreshEntity(item);
         }
      }
   }

   private static ItemStack[] createRewardStacks(RandomSource random, OneBlockPhase.LootEntry[] lootEntries, boolean includeAllLoot) {
      if (lootEntries.length == 0) {
         return new ItemStack[0];
      }

      int itemCount = includeAllLoot ? lootEntries.length : 3 + random.nextInt(3);
      ItemStack[] stacks = new ItemStack[itemCount];

      for (int i = 0; i < itemCount; i++) {
         OneBlockPhase.LootEntry entry = includeAllLoot ? lootEntries[i] : lootEntries[random.nextInt(lootEntries.length)];
         int count = entry.minCount() + random.nextInt(entry.maxCount() - entry.minCount() + 1);
         stacks[i] = new ItemStack(entry.item(), count);
      }

      return stacks;
   }

   private static void fillChest(RandomSource random, ChestBlockEntity chest, OneBlockPhase.LootEntry[] lootEntries) {
      if (lootEntries.length != 0) {
         int itemCount = 3 + random.nextInt(3);

         for (int i = 0; i < itemCount; i++) {
            OneBlockPhase.LootEntry entry = lootEntries[random.nextInt(lootEntries.length)];
            int count = entry.minCount() + random.nextInt(entry.maxCount() - entry.minCount() + 1);
            int slot = findChestSlot(random, chest);
            if (slot >= 0) {
               chest.setItem(slot, new ItemStack(entry.item(), count));
            }
         }

         chest.setChanged();
      }
   }

   private static void fillChestWithAll(RandomSource random, ChestBlockEntity chest, OneBlockPhase.LootEntry[] lootEntries) {
      for (OneBlockPhase.LootEntry entry : lootEntries) {
         int count = entry.minCount() + random.nextInt(entry.maxCount() - entry.minCount() + 1);
         int slot = findChestSlot(random, chest);
         if (slot >= 0) {
            chest.setItem(slot, new ItemStack(entry.item(), count));
         }
      }

      chest.setChanged();
   }

   private static int findChestSlot(RandomSource random, ChestBlockEntity chest) {
      int startSlot = random.nextInt(chest.getContainerSize());

      for (int offset = 0; offset < chest.getContainerSize(); offset++) {
         int slot = (startSlot + offset) % chest.getContainerSize();
         if (chest.getItem(slot).isEmpty()) {
            return slot;
         }
      }

      return -1;
   }

   private static void trySpawnPhaseEntity(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, long generatedCount, ServerPlayer player) {
      if (phase != OneBlockPhase.STARTER && phase != OneBlockPhase.FOREST_AND_FARMING) {
         EntityType<?>[] entityTypes = phase.entityTypes();
         if (entityTypes.length != 0
            && !(
               level.getRandom().nextDouble()
                  >= (Double)OneBlockConfig.EVENT_CHANCES.entityChance.get() * OneBlockPerks.chanceMultiplier(OneBlockSavedData.get(level))
            )) {
            Optional<BlockPos> spawnPos = findSafeEntitySpawnPos(level, centerPos);
            if (!spawnPos.isEmpty()) {
               EntityType<?> entityType = entityTypes[level.getRandom().nextInt(entityTypes.length)];
               Entity entity = entityType.spawn(level, spawnPos.get(), MobSpawnType.TRIGGERED);
               if (entity != null) {
                  entity.setDeltaMovement(0.0, 0.0, 0.0);
               }
            }
         }
      } else {
         trySpawnPassiveAnimalEvent(level, centerPos, generatedCount, player, false);
      }
   }

   private static boolean tryStartPostBreakEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      long generatedCount = OneBlockSavedData.get(level).getGeneratedCount();
      if (generatedCount < (Long)OneBlockConfig.BLOCK_COUNT_GATES.minRandomRewardChestCount.get()) {
         return false;
      }

      long gameTime = level.getGameTime();
      long nextAllowedGameTime = NEXT_POST_BREAK_EVENT_GAME_TIME.getOrDefault(level.dimension(), 0L);
      if (gameTime >= nextAllowedGameTime
         && !(
            level.getRandom().nextDouble()
               >= (Double)OneBlockConfig.EVENT_CHANCES.postBreakEventChance.get() * OneBlockPerks.chanceMultiplier(OneBlockSavedData.get(level))
         )) {
         OneBlockCore.OneBlockEventType[] eventTypes = getAvailableEventTypes(phase);
         int startIndex = level.getRandom().nextInt(eventTypes.length);

         for (int offset = 0; offset < eventTypes.length; offset++) {
            OneBlockCore.OneBlockEventType eventType = eventTypes[(startIndex + offset) % eventTypes.length];
            if (tryTriggerPostBreakEvent(level, centerPos, phase, player, eventType)) {
               NEXT_POST_BREAK_EVENT_GAME_TIME.put(level.dimension(), gameTime + (Long)OneBlockConfig.COOLDOWNS.postBreakEventCooldownTicks.get());
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static OneBlockCore.OneBlockEventType[] getAvailableEventTypes(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER -> new OneBlockCore.OneBlockEventType[]{OneBlockCore.OneBlockEventType.SUPPLY_CHEST, OneBlockCore.OneBlockEventType.WANDERING_TRADER};
         case FOREST_AND_FARMING -> new OneBlockCore.OneBlockEventType[]{
            OneBlockCore.OneBlockEventType.SUPPLY_CHEST,
            OneBlockCore.OneBlockEventType.ANIMAL_PAIR,
            OneBlockCore.OneBlockEventType.WANDERING_TRADER,
            OneBlockCore.OneBlockEventType.METEOR
         };
         case STONE_CAVES, DEEP_CAVES, DESERT_AND_OCEAN, SNOW_AND_TAIGA, JUNGLE_AND_SWAMP -> new OneBlockCore.OneBlockEventType[]{
            OneBlockCore.OneBlockEventType.MINING_CACHE,
            OneBlockCore.OneBlockEventType.SUPPLY_CHEST,
            OneBlockCore.OneBlockEventType.CAVE_AMBUSH,
            OneBlockCore.OneBlockEventType.WANDERING_TRADER,
            OneBlockCore.OneBlockEventType.METEOR
         };
         case DUNGEON -> new OneBlockCore.OneBlockEventType[]{
            OneBlockCore.OneBlockEventType.SUPPLY_CHEST,
            OneBlockCore.OneBlockEventType.CAVE_AMBUSH,
            OneBlockCore.OneBlockEventType.CAVE_AMBUSH,
            OneBlockCore.OneBlockEventType.WANDERING_TRADER,
            OneBlockCore.OneBlockEventType.METEOR
         };
         case NETHER, END, ENDGAME -> new OneBlockCore.OneBlockEventType[]{
            OneBlockCore.OneBlockEventType.SUPPLY_CHEST,
            OneBlockCore.OneBlockEventType.CAVE_AMBUSH,
            OneBlockCore.OneBlockEventType.WANDERING_TRADER,
            OneBlockCore.OneBlockEventType.METEOR
         };
      };
   }

   private static boolean tryTriggerPostBreakEvent(
      ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player, OneBlockCore.OneBlockEventType eventType
   ) {
      return switch (eventType) {
         case SUPPLY_CHEST -> triggerSupplyChestEvent(level, centerPos, phase, player);
         case ANIMAL_PAIR -> triggerAnimalPairEvent(level, centerPos, phase, player);
         case MINING_CACHE -> triggerMiningCacheEvent(level, centerPos, phase, player);
         case CAVE_AMBUSH -> tryScheduleMonsterWave(level, centerPos, phase, player);
         case WANDERING_TRADER -> triggerWanderingTraderEvent(level, centerPos, phase, player);
         case METEOR -> triggerMeteorEvent(level, centerPos, phase, player);
      };
   }

   private static boolean triggerSupplyChestEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      long generatedCount = OneBlockSavedData.get(level).getGeneratedCount();
      if (!canPlaceRandomThemedChest(generatedCount)) {
         return false;
      }

      OneBlockCore.ThemedChestType theme = chooseThemedChestType(level.getRandom(), phase, generatedCount);
      if (!placeEventChest(level, centerPos, lootForTheme(theme), phase, player)) {
         return false;
      }

      if (level.getBlockState(centerPos).is(Blocks.CHEST)) {
         OneBlockSavedData.get(level).beginRewardChest(generatedCount);
      }

      LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Supply Chest - " + theme.displayName());
      OneBlockPresentation.announceSupplyChestEvent(player, centerPos, theme.displayName());
      trackThemedChestPlacement(level, centerPos, theme, player);
      return true;
   }

   private static boolean triggerAnimalPairEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      return trySpawnPassiveAnimalEvent(level, centerPos, OneBlockSavedData.get(level).getGeneratedCount(), player, true);
   }

   private static boolean trySpawnPassiveAnimalEvent(ServerLevel level, BlockPos centerPos, long generatedCount, ServerPlayer player, boolean forcePair) {
      if (!canTryPassiveAnimalEvent(level, generatedCount)) {
         return false;
      }

      if (!forcePair
         && level.getRandom().nextDouble()
            >= (Double)OneBlockConfig.EVENT_CHANCES.entityChance.get() * OneBlockPerks.chanceMultiplier(OneBlockSavedData.get(level))) {
         return false;
      }

      EntityType<?> entityType = getPassiveAnimalEntityType(level.getRandom(), generatedCount);
      Set<BlockPos> usedPositions = new HashSet<>();
      Optional<BlockPos> firstPos = findSafeEntitySpawnPos(level, centerPos, usedPositions);
      if (firstPos.isEmpty()) {
         delayPassiveAnimalRetry(level, generatedCount);
         return false;
      }

      usedPositions.add(firstPos.get());
      Optional<BlockPos> secondPos = forcePair ? findSafeEntitySpawnPos(level, centerPos, usedPositions) : Optional.empty();
      int spawnedCount = 0;
      Entity firstEntity = entityType.spawn(level, firstPos.get(), MobSpawnType.TRIGGERED);
      if (firstEntity != null) {
         firstEntity.setDeltaMovement(0.0, 0.0, 0.0);
         spawnedCount++;
      }

      if (secondPos.isPresent()) {
         Entity secondEntity = entityType.spawn(level, secondPos.get(), MobSpawnType.TRIGGERED);
         if (secondEntity != null) {
            secondEntity.setDeltaMovement(0.0, 0.0, 0.0);
            spawnedCount++;
         }
      }

      if (spawnedCount == 0) {
         delayPassiveAnimalRetry(level, generatedCount);
         return false;
      } else {
         NEXT_PASSIVE_ANIMAL_BLOCK_COUNT.put(level.dimension(), generatedCount + (Long)OneBlockConfig.BLOCK_COUNT_GATES.passiveAnimalBlockCooldown.get());
         LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Passive Animal");
         OneBlockPresentation.announceAnimalEvent(player, centerPos, entityType);
         return true;
      }
   }

   private static boolean triggerMiningCacheEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      OneBlockPhase.LootEntry[] lootEntries = phase.startCount() >= OneBlockPhase.DEEP_CAVES.startCount() ? DEEP_MINING_CACHE_LOOT : MINING_CHEST_LOOT;
      if (!placeEventChest(level, centerPos, lootEntries, phase, player)) {
         return false;
      }

      if (level.getBlockState(centerPos).is(Blocks.CHEST)) {
         OneBlockSavedData.get(level).beginRewardChest(OneBlockSavedData.get(level).getGeneratedCount());
      }

      LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Mining Cache");
      OneBlockPresentation.announceMiningCacheEvent(player, centerPos);
      return true;
   }

   private static boolean placeEventChest(
      ServerLevel level, BlockPos centerPos, OneBlockPhase.LootEntry[] lootEntries, OneBlockPhase phase, ServerPlayer player
   ) {
      return placeRewardChestOrFallback(level, centerPos, lootEntries, false, player, phase);
   }

   private static boolean triggerWanderingTraderEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      return OneBlockSavedData.get(level).getGeneratedCount() < OneBlockConfig.BLOCK_COUNT_GATES.minTraderCount.get()
         ? false
         : spawnWanderingTrader(level, centerPos, phase, player);
   }

   private static boolean spawnWanderingTrader(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      Optional<BlockPos> spawnPos = findSafeTraderSpawnPos(level, centerPos);
      if (spawnPos.isEmpty()) {
         return false;
      } else if (EntityType.WANDERING_TRADER.spawn(level, spawnPos.get(), MobSpawnType.TRIGGERED) instanceof WanderingTrader trader) {
         trader.setDeltaMovement(0.0, 0.0, 0.0);
         trader.setCustomName(Component.literal("Wandering Trader"));
         trader.setCustomNameVisible(true);
         trader.setDespawnDelay(((Long)OneBlockConfig.COOLDOWNS.traderDespawnTicks.get()).intValue());
         MerchantOffers offers = trader.getOffers();
         offers.clear();
         offers.addAll(traderOffers(phase));
         LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Wandering Trader");
         OneBlockPresentation.announceTraderEvent(player, spawnPos.get());
         return true;
      } else {
         return false;
      }
   }

   public static boolean debugForceTrader(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      return spawnWanderingTrader(level, centerPos, phase, player);
   }

   private static MerchantOffers traderOffers(OneBlockPhase phase) {
      MerchantOffers offers = new MerchantOffers();

      for (OneBlockCore.TradeOffer trade : traderTradeTable(phase)) {
         offers.add(
            new MerchantOffer(new ItemCost(trade.buyItem(), trade.buyCount()), new ItemStack(trade.sellItem(), trade.sellCount()), trade.maxUses(), 0, 0.0F)
         );
      }

      return offers;
   }

   private static OneBlockCore.TradeOffer[] traderTradeTable(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Blocks.DIRT.asItem(), 8, Items.BREAD, 1, 8),
            new OneBlockCore.TradeOffer(Blocks.OAK_PLANKS.asItem(), 4, Items.TORCH, 2, 8),
            new OneBlockCore.TradeOffer(Items.STICK, 10, Items.FLINT, 3, 8),
            new OneBlockCore.TradeOffer(Items.WHEAT_SEEDS, 8, Items.EGG, 3, 8),
            new OneBlockCore.TradeOffer(Items.APPLE, 8, Items.LEAD, 1, 4),
            new OneBlockCore.TradeOffer(Blocks.OAK_LOG.asItem(), 8, Items.SADDLE, 1, 2)
         };
         case FOREST_AND_FARMING -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.WHEAT_SEEDS, 12, Items.BREAD, 2, 8),
            new OneBlockCore.TradeOffer(Blocks.HAY_BLOCK.asItem(), 2, Items.BONE_MEAL, 6, 8),
            new OneBlockCore.TradeOffer(Items.POTATO, 10, Items.EGG, 3, 8),
            new OneBlockCore.TradeOffer(Items.CARROT, 10, Items.GOLDEN_CARROT, 2, 6),
            new OneBlockCore.TradeOffer(Items.WHEAT, 16, Items.NAME_TAG, 1, 3),
            new OneBlockCore.TradeOffer(Items.EGG, 12, Items.LEAD, 1, 3)
         };
         case STONE_CAVES -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Blocks.COBBLESTONE.asItem(), 16, Items.COAL, 4, 8),
            new OneBlockCore.TradeOffer(Items.COAL, 8, Items.IRON_INGOT, 1, 8),
            new OneBlockCore.TradeOffer(Items.RAW_COPPER, 10, Items.IRON_INGOT, 2, 8),
            new OneBlockCore.TradeOffer(Blocks.COBBLESTONE.asItem(), 24, Items.IRON_PICKAXE, 1, 2),
            new OneBlockCore.TradeOffer(Items.COAL, 6, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.RAW_IRON, 14, Items.IRON_CHESTPLATE, 1, 2)
         };
         case DEEP_CAVES -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.RAW_COPPER, 12, Items.IRON_INGOT, 2, 8),
            new OneBlockCore.TradeOffer(Items.RAW_IRON, 8, Items.REDSTONE, 6, 8),
            new OneBlockCore.TradeOffer(Items.REDSTONE, 12, Items.LAPIS_LAZULI, 4, 8),
            new OneBlockCore.TradeOffer(Items.IRON_INGOT, 10, Items.DIAMOND, 1, 2),
            new OneBlockCore.TradeOffer(Items.RAW_COPPER, 8, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.RAW_IRON, 10, Blocks.MOSS_BLOCK.asItem(), 6, 6)
         };
         case DESERT_AND_OCEAN -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Blocks.SANDSTONE.asItem(), 16, Items.PRISMARINE_CRYSTALS, 3, 8),
            new OneBlockCore.TradeOffer(Items.KELP, 12, Items.COOKED_COD, 4, 8),
            new OneBlockCore.TradeOffer(Blocks.SANDSTONE.asItem(), 20, Items.COOKED_COD, 6, 8),
            new OneBlockCore.TradeOffer(Items.CLAY_BALL, 10, Items.PRISMARINE_CRYSTALS, 3, 8),
            new OneBlockCore.TradeOffer(Items.CLAY_BALL, 8, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.COOKED_COD, 10, Items.TRIDENT, 1, 1)
         };
         case SNOW_AND_TAIGA -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.SNOWBALL, 16, Items.SWEET_BERRIES, 6, 8),
            new OneBlockCore.TradeOffer(Blocks.PACKED_ICE.asItem(), 6, Items.COOKED_RABBIT, 3, 8),
            new OneBlockCore.TradeOffer(Items.SWEET_BERRIES, 10, Items.BONE_MEAL, 4, 8),
            new OneBlockCore.TradeOffer(Items.COOKED_RABBIT, 6, Items.RABBIT_FOOT, 1, 4),
            new OneBlockCore.TradeOffer(Items.SNOWBALL, 12, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.COOKED_RABBIT, 8, Items.WOLF_ARMOR, 1, 1)
         };
         case JUNGLE_AND_SWAMP -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.SLIME_BALL, 8, Items.EMERALD, 1, 4),
            new OneBlockCore.TradeOffer(Blocks.MUD.asItem(), 12, Items.VINE, 6, 8),
            new OneBlockCore.TradeOffer(Items.COCOA_BEANS, 10, Items.BONE_MEAL, 4, 8),
            new OneBlockCore.TradeOffer(Items.MANGROVE_PROPAGULE, 4, Items.SLIME_BALL, 6, 8),
            new OneBlockCore.TradeOffer(Blocks.MUD.asItem(), 10, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.COCOA_BEANS, 12, Blocks.MOSS_BLOCK.asItem(), 6, 6)
         };
         case DUNGEON -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.ARROW, 16, Items.IRON_INGOT, 2, 8),
            new OneBlockCore.TradeOffer(Items.IRON_INGOT, 6, Items.SHIELD, 1, 4),
            new OneBlockCore.TradeOffer(Items.GOLD_INGOT, 6, Items.GOLDEN_APPLE, 1, 2),
            new OneBlockCore.TradeOffer(Items.IRON_INGOT, 8, Items.BOW, 1, 2),
            new OneBlockCore.TradeOffer(Items.ARROW, 20, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.IRON_INGOT, 8, Blocks.MOSS_BLOCK.asItem(), 6, 6)
         };
         case NETHER -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Blocks.NETHERRACK.asItem(), 8, Items.GOLD_NUGGET, 2, 8),
            new OneBlockCore.TradeOffer(Items.QUARTZ, 4, Items.ENDER_PEARL, 1, 4),
            new OneBlockCore.TradeOffer(Items.GOLD_NUGGET, 18, Items.GOLD_INGOT, 1, 8),
            new OneBlockCore.TradeOffer(Items.GLOWSTONE_DUST, 8, Items.BLAZE_POWDER, 2, 8),
            new OneBlockCore.TradeOffer(Blocks.NETHERRACK.asItem(), 12, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.GOLD_INGOT, 10, Items.NETHERITE_SCRAP, 1, 2)
         };
         case END -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.CHORUS_FRUIT, 8, Items.ENDER_PEARL, 2, 8),
            new OneBlockCore.TradeOffer(Items.AMETHYST_SHARD, 6, Items.EXPERIENCE_BOTTLE, 3, 6),
            new OneBlockCore.TradeOffer(Items.ENDER_PEARL, 6, Items.ENDER_EYE, 2, 6),
            new OneBlockCore.TradeOffer(Items.ARROW, 16, Items.AMETHYST_SHARD, 4, 8),
            new OneBlockCore.TradeOffer(Items.ARROW, 20, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.CHORUS_FRUIT, 16, Items.ELYTRA, 1, 1)
         };
         case ENDGAME -> new OneBlockCore.TradeOffer[]{
            new OneBlockCore.TradeOffer(Items.EMERALD, 4, Items.DIAMOND, 1, 4),
            new OneBlockCore.TradeOffer(Items.ANCIENT_DEBRIS, 2, Items.NETHER_STAR, 1, 1),
            new OneBlockCore.TradeOffer(Items.EXPERIENCE_BOTTLE, 10, Items.EMERALD, 3, 6),
            new OneBlockCore.TradeOffer(Items.GOLD_INGOT, 10, Items.ENDER_PEARL, 4, 6),
            new OneBlockCore.TradeOffer(Blocks.OBSIDIAN.asItem(), 6, Blocks.DIRT.asItem(), 16, 8),
            new OneBlockCore.TradeOffer(Items.NETHER_STAR, 1, Items.TOTEM_OF_UNDYING, 1, 1)
         };
      };
   }

   private static boolean triggerMeteorEvent(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      return OneBlockSavedData.get(level).getGeneratedCount() < OneBlockConfig.BLOCK_COUNT_GATES.minMeteorCount.get()
         ? false
         : scheduleMeteorImpact(level, centerPos, player);
   }

   private static boolean scheduleMeteorImpact(ServerLevel level, BlockPos centerPos, ServerPlayer player) {
      if (PENDING_METEOR_IMPACTS.containsKey(level.dimension())) {
         return false;
      }

      Optional<BlockPos> impactPosCandidate = findSafeEntitySpawnPos(level, centerPos);
      if (impactPosCandidate.isEmpty()) {
         return false;
      }

      BlockPos impactPos = impactPosCandidate.get().immutable();
      long gameTime = level.getGameTime();
      long impactGameTime = gameTime + (Long)OneBlockConfig.COOLDOWNS.meteorWarningDelayTicks.get();
      PENDING_METEOR_IMPACTS.put(level.dimension(), new OneBlockCore.PendingMeteorImpact(player.getUUID(), impactPos, gameTime, impactGameTime));
      LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Meteor");
      OneBlockPresentation.announceMeteorWarning(player, impactPos);
      return true;
   }

   public static boolean debugForceMeteor(ServerLevel level, BlockPos centerPos, ServerPlayer player) {
      return scheduleMeteorImpact(level, centerPos, player);
   }

   private static void tryTriggerMinibossEncounter(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, long generatedCount, ServerPlayer player) {
      long interval = (Long)OneBlockConfig.BLOCK_COUNT_GATES.minibossIntervalCount.get();
      if (generatedCount != 0L && generatedCount % interval == 0L) {
         spawnMiniboss(level, centerPos, phase, player);
      }
   }

   private static boolean spawnMiniboss(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      Optional<BlockPos> spawnPos = findSafeMonsterWaveSpawnPos(level, centerPos, Set.of());
      if (spawnPos.isEmpty()) {
         return false;
      } else {
         OneBlockCore.MinibossSpec spec = minibossSpec(phase);
         if (spec.entityType().spawn(level, spawnPos.get(), MobSpawnType.TRIGGERED) instanceof Mob mob) {
            mob.setDeltaMovement(0.0, 0.0, 0.0);
            mob.setCustomName(Component.literal(spec.displayName()));
            mob.setCustomNameVisible(true);
            applyMinibossAttributes(mob, spec);
            TRACKED_MINIBOSSES.add(mob.getUUID());
            OneBlockPresentation.announceMinibossEvent(player, spawnPos.get(), spec.displayName());
            return true;
         } else {
            return false;
         }
      }
   }

   public static boolean debugForceMiniboss(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      return spawnMiniboss(level, centerPos, phase, player);
   }

   private static void applyMinibossAttributes(Mob mob, OneBlockCore.MinibossSpec spec) {
      AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
      if (maxHealth != null) {
         maxHealth.setBaseValue(maxHealth.getBaseValue() * spec.healthMultiplier());
         mob.setHealth((float)maxHealth.getValue());
      }

      AttributeInstance attackDamage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attackDamage != null) {
         attackDamage.setBaseValue(attackDamage.getBaseValue() * spec.damageMultiplier());
      }
   }

   private static OneBlockCore.MinibossSpec minibossSpec(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER, FOREST_AND_FARMING, STONE_CAVES, DEEP_CAVES, DESERT_AND_OCEAN, SNOW_AND_TAIGA, JUNGLE_AND_SWAMP -> new OneBlockCore.MinibossSpec(
            EntityType.VINDICATOR, "Rogue Vindicator", 2.0, 1.5
         );
         case DUNGEON -> new OneBlockCore.MinibossSpec(EntityType.VINDICATOR, "Dungeon Warlord", 3.0, 2.0);
         case NETHER -> new OneBlockCore.MinibossSpec(EntityType.PIGLIN_BRUTE, "Nether Warbrute", 1.5, 1.3);
         case END, ENDGAME -> new OneBlockCore.MinibossSpec(EntityType.RAVAGER, "Endless Ravager", 1.3, 1.2);
      };
   }

   public static void onMinibossDeath(LivingDropsEvent event) {
      if (TRACKED_MINIBOSSES.remove(event.getEntity().getUUID())) {
         LivingEntity entity = event.getEntity();
         Level level = entity.level();
         event.getDrops().add(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.DIAMOND, 1)));
         event.getDrops().add(new ItemEntity(level, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.EMERALD, 2)));
         if (event.getSource().getEntity() instanceof ServerPlayer player) {
            OneBlockSavedData data = OneBlockSavedData.get(player.serverLevel());
            data.incrementMinibossesDefeated();
            OneBlockAchievements.onMinibossDefeated(player, data);
         }
      }
   }

   private static OneBlockCore.ThemedChestType chooseThemedChestType(RandomSource random, OneBlockPhase phase, long generatedCount) {
      OneBlockCore.ThemedChestType[] themes = availableChestThemes(phase, generatedCount);
      return themes[random.nextInt(themes.length)];
   }

   private static OneBlockCore.ThemedChestType[] availableChestThemes(OneBlockPhase phase, long generatedCount) {
      return switch (phase) {
         case STARTER -> new OneBlockCore.ThemedChestType[]{OneBlockCore.ThemedChestType.BUILDING, OneBlockCore.ThemedChestType.FARMING};
         case FOREST_AND_FARMING -> new OneBlockCore.ThemedChestType[]{OneBlockCore.ThemedChestType.FARMING, OneBlockCore.ThemedChestType.BUILDING};
         case STONE_CAVES, DEEP_CAVES, DESERT_AND_OCEAN, SNOW_AND_TAIGA, JUNGLE_AND_SWAMP -> new OneBlockCore.ThemedChestType[]{
            OneBlockCore.ThemedChestType.MINING,
            OneBlockCore.ThemedChestType.MINING,
            OneBlockCore.ThemedChestType.BUILDING,
            OneBlockCore.ThemedChestType.COMBAT
         };
         case DUNGEON -> new OneBlockCore.ThemedChestType[]{
            OneBlockCore.ThemedChestType.COMBAT,
            OneBlockCore.ThemedChestType.COMBAT,
            OneBlockCore.ThemedChestType.MOB_DROP,
            OneBlockCore.ThemedChestType.MINING
         };
         case NETHER -> new OneBlockCore.ThemedChestType[]{
            OneBlockCore.ThemedChestType.NETHER, OneBlockCore.ThemedChestType.NETHER, OneBlockCore.ThemedChestType.COMBAT
         };
         case END -> new OneBlockCore.ThemedChestType[]{
            OneBlockCore.ThemedChestType.END, OneBlockCore.ThemedChestType.END, OneBlockCore.ThemedChestType.COMBAT
         };
         case ENDGAME -> new OneBlockCore.ThemedChestType[]{
            OneBlockCore.ThemedChestType.ENDGAME_RESOURCE,
            OneBlockCore.ThemedChestType.ENDGAME_RESOURCE,
            OneBlockCore.ThemedChestType.END,
            OneBlockCore.ThemedChestType.COMBAT
         };
      };
   }

   private static OneBlockPhase.LootEntry[] lootForTheme(OneBlockCore.ThemedChestType theme) {
      return switch (theme) {
         case FARMING -> FARMING_CHEST_LOOT;
         case BUILDING -> BUILDING_CHEST_LOOT;
         case MINING -> MINING_CHEST_LOOT;
         case COMBAT -> COMBAT_CHEST_LOOT;
         case MOB_DROP -> MOB_DROP_CHEST_LOOT;
         case NETHER -> NETHER_CHEST_LOOT;
         case END -> END_CHEST_LOOT;
         case ENDGAME_RESOURCE -> ENDGAME_RESOURCE_CHEST_LOOT;
      };
   }

   private static boolean canTryPassiveAnimalEvent(ServerLevel level, long generatedCount) {
      return generatedCount >= (Long)OneBlockConfig.BLOCK_COUNT_GATES.minPassiveAnimalCount.get()
         && generatedCount >= NEXT_PASSIVE_ANIMAL_BLOCK_COUNT.getOrDefault(level.dimension(), 0L);
   }

   private static void delayPassiveAnimalRetry(ServerLevel level, long generatedCount) {
      NEXT_PASSIVE_ANIMAL_BLOCK_COUNT.put(level.dimension(), generatedCount + (Long)OneBlockConfig.BLOCK_COUNT_GATES.passiveAnimalFailedBlockCooldown.get());
   }

   private static EntityType<?> getPassiveAnimalEntityType(RandomSource random, long generatedCount) {
      if (generatedCount < (Long)OneBlockConfig.BLOCK_COUNT_GATES.minStrongPassiveAnimalCount.get()) {
         return EntityType.CHICKEN;
      }

      EntityType<?>[] entityTypes = new EntityType[]{EntityType.CHICKEN, EntityType.CHICKEN, EntityType.PIG, EntityType.COW, EntityType.SHEEP};
      return entityTypes[random.nextInt(entityTypes.length)];
   }

   private static boolean tryScheduleMonsterWave(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, ServerPlayer player) {
      if (allowsMonsterWaves(phase) && !PENDING_MONSTER_WAVES.containsKey(level.dimension())) {
         long gameTime = level.getGameTime();
         long nextAllowedGameTime = NEXT_MONSTER_WAVE_GAME_TIME.getOrDefault(level.dimension(), 0L);
         if (gameTime < nextAllowedGameTime) {
            return false;
         }

         if (findSafeMonsterWaveSpawnPos(level, centerPos, Set.of()).isEmpty()) {
            return false;
         }

         int mobCount = monsterWaveSize(level.getRandom(), phase);
         PENDING_MONSTER_WAVES.put(
            level.dimension(),
            new OneBlockCore.PendingMonsterWave(
               player.getUUID(), centerPos.immutable(), phase, gameTime + (Long)OneBlockConfig.COOLDOWNS.monsterWaveWarningDelayTicks.get(), mobCount
            )
         );
         NEXT_MONSTER_WAVE_GAME_TIME.put(level.dimension(), gameTime + (Long)OneBlockConfig.COOLDOWNS.monsterWaveCooldownTicks.get());
         LAST_POST_BREAK_EVENT_TYPE.put(level.dimension(), "Cave Ambush");
         OneBlockPresentation.announceMonsterWaveWarning(player, centerPos, phase);
         return true;
      } else {
         return false;
      }
   }

   private static boolean allowsMonsterWaves(OneBlockPhase phase) {
      return phase.startCount() >= OneBlockPhase.STONE_CAVES.startCount();
   }

   private static int monsterWaveSize(RandomSource random, OneBlockPhase phase) {
      return switch (phase) {
         case STONE_CAVES -> 1 + random.nextInt(3);
         case DEEP_CAVES, DESERT_AND_OCEAN, SNOW_AND_TAIGA, JUNGLE_AND_SWAMP -> 2 + random.nextInt(3);
         case DUNGEON -> 3 + random.nextInt(3);
         case NETHER -> 2 + random.nextInt(3);
         case END -> 3 + random.nextInt(3);
         case ENDGAME -> 4 + random.nextInt(3);
         default -> 0;
      };
   }

   private static int spawnMonsterWave(ServerLevel level, BlockPos centerPos, OneBlockPhase phase, int mobCount) {
      Set<BlockPos> usedPositions = new HashSet<>();
      int spawnedCount = 0;

      for (int i = 0; i < mobCount; i++) {
         Optional<BlockPos> spawnPos = findSafeMonsterWaveSpawnPos(level, centerPos, usedPositions);
         if (spawnPos.isEmpty()) {
            break;
         }

         usedPositions.add(spawnPos.get());
         EntityType<?> entityType = getMonsterWaveEntityType(level.getRandom(), phase);
         Entity entity = entityType.spawn(level, spawnPos.get(), MobSpawnType.TRIGGERED);
         if (entity != null) {
            entity.setDeltaMovement(0.0, 0.0, 0.0);
            if (entityType == EntityType.ZOMBIE
               && entity instanceof Zombie zombie
               && level.getRandom().nextDouble() < (Double)OneBlockConfig.EVENT_CHANCES.eliteZombieChance.get()) {
               equipEliteZombie(zombie, level.getRandom());
            }

            spawnedCount++;
         }
      }

      return spawnedCount;
   }

   private static void equipEliteZombie(Zombie zombie, RandomSource random) {
      DyeColor[] dyeColors = DyeColor.values();
      int rgb = dyeColors[random.nextInt(dyeColors.length)].getTextureDiffuseColor();
      zombie.setItemSlot(EquipmentSlot.HEAD, dyedLeatherArmor(Items.LEATHER_HELMET, rgb));
      zombie.setItemSlot(EquipmentSlot.CHEST, dyedLeatherArmor(Items.LEATHER_CHESTPLATE, rgb));
      zombie.setItemSlot(EquipmentSlot.LEGS, dyedLeatherArmor(Items.LEATHER_LEGGINGS, rgb));
      zombie.setItemSlot(EquipmentSlot.FEET, dyedLeatherArmor(Items.LEATHER_BOOTS, rgb));
      zombie.setItemSlot(EquipmentSlot.MAINHAND, enchantedIronSword(zombie.level().registryAccess()));

      for (EquipmentSlot slot : EquipmentSlot.values()) {
         zombie.setDropChance(slot, 0.15F);
      }

      zombie.setCustomName(Component.literal("Marauder"));
      zombie.setCustomNameVisible(true);
   }

   private static ItemStack dyedLeatherArmor(Item item, int rgb) {
      ItemStack stack = new ItemStack(item);
      stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, true));
      return stack;
   }

   private static ItemStack enchantedIronSword(RegistryAccess registryAccess) {
      ItemStack stack = new ItemStack(Items.IRON_SWORD);
      Holder<Enchantment> sharpness = registryAccess.registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
      Mutable enchantments = new Mutable(ItemEnchantments.EMPTY);
      enchantments.set(sharpness, 1);
      EnchantmentHelper.setEnchantments(stack, enchantments.toImmutable());
      return stack;
   }

   private static Optional<BlockPos> findSafeMonsterWaveSpawnPos(ServerLevel level, BlockPos centerPos, Set<BlockPos> usedPositions) {
      int startIndex = level.getRandom().nextInt(MONSTER_WAVE_SPAWN_OFFSETS.length);

      for (int offset = 0; offset < MONSTER_WAVE_SPAWN_OFFSETS.length; offset++) {
         int[] candidateOffset = MONSTER_WAVE_SPAWN_OFFSETS[(startIndex + offset) % MONSTER_WAVE_SPAWN_OFFSETS.length];
         BlockPos candidate = centerPos.offset(candidateOffset[0], candidateOffset[1], candidateOffset[2]);
         if (!usedPositions.contains(candidate) && isSafeEntitySpawnPos(level, candidate)) {
            return Optional.of(candidate);
         }
      }

      return Optional.empty();
   }

   private static EntityType<?> getMonsterWaveEntityType(RandomSource random, OneBlockPhase phase) {
      EntityType<?>[] entityTypes = switch (phase) {
         case STONE_CAVES -> new EntityType[]{EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER};
         case DEEP_CAVES, DESERT_AND_OCEAN, SNOW_AND_TAIGA, JUNGLE_AND_SWAMP -> new EntityType[]{
            EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CAVE_SPIDER
         };
         case DUNGEON -> new EntityType[]{EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.CAVE_SPIDER};
         case NETHER -> new EntityType[]{
            EntityType.ZOMBIFIED_PIGLIN, EntityType.ZOMBIFIED_PIGLIN, EntityType.MAGMA_CUBE, EntityType.MAGMA_CUBE, EntityType.BLAZE
         };
         case END -> new EntityType[]{EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.SHULKER};
         case ENDGAME -> new EntityType[]{EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.SHULKER, EntityType.WITHER_SKELETON};
         default -> new EntityType[]{EntityType.ZOMBIE};
      };
      return entityTypes[random.nextInt(entityTypes.length)];
   }

   private static Optional<BlockPos> findSafeTraderSpawnPos(ServerLevel level, BlockPos centerPos) {
      for (int[] offset : TRADER_SPAWN_OFFSETS) {
         BlockPos candidate = centerPos.offset(offset[0], offset[1], offset[2]);
         if (isSafeEntitySpawnPos(level, candidate)) {
            return Optional.of(candidate);
         }
      }

      return Optional.empty();
   }

   private static Optional<BlockPos> findSafeEntitySpawnPos(ServerLevel level, BlockPos centerPos) {
      return findSafeEntitySpawnPos(level, centerPos, Set.of());
   }

   private static Optional<BlockPos> findSafeEntitySpawnPos(ServerLevel level, BlockPos centerPos, Set<BlockPos> usedPositions) {
      int startIndex = level.getRandom().nextInt(ENTITY_SPAWN_OFFSETS.length);

      for (int offset = 0; offset < ENTITY_SPAWN_OFFSETS.length; offset++) {
         int[] candidateOffset = ENTITY_SPAWN_OFFSETS[(startIndex + offset) % ENTITY_SPAWN_OFFSETS.length];
         BlockPos candidate = centerPos.offset(candidateOffset[0], candidateOffset[1], candidateOffset[2]);
         if (!usedPositions.contains(candidate) && isSafeEntitySpawnPos(level, candidate)) {
            return Optional.of(candidate);
         }
      }

      return Optional.empty();
   }

   private static boolean isSafeEntitySpawnPos(ServerLevel level, BlockPos pos) {
      BlockPos below = pos.below();
      return level.hasChunkAt(pos)
         && level.hasChunkAt(below)
         && level.getBlockState(pos).isAir()
         && level.getBlockState(pos.above()).isAir()
         && level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)
         && level.getEntitiesOfClass(Player.class, new AABB(pos)).isEmpty();
   }

   private static BlockState getDefaultActiveState(Block block) {
      BlockState state = block.defaultBlockState();
      if (block instanceof LeavesBlock && state.hasProperty(LeavesBlock.PERSISTENT)) {
         state = (BlockState)state.setValue(LeavesBlock.PERSISTENT, true);
      }

      if (block instanceof FarmBlock && state.hasProperty(FarmBlock.MOISTURE)) {
         state = (BlockState)state.setValue(FarmBlock.MOISTURE, 7);
      }

      return state;
   }

   private static boolean isSafeActiveState(ServerLevel level, BlockPos pos, BlockState state) {
      return !state.isAir() && !(state.getBlock() instanceof FallingBlock) && state.canSurvive(level, pos);
   }

   private static void clearStarterSpace(ServerLevel level, BlockPos center) {
      for (int x = -3; x <= 3; x++) {
         for (int y = -1; y <= 3; y++) {
            for (int z = -3; z <= 3; z++) {
               level.setBlockAndUpdate(center.offset(x, y, z), Blocks.AIR.defaultBlockState());
            }
         }
      }
   }

   public record EventDebugInfo(
      OneBlockPhase phase, boolean eventsAllowedNow, long eventCooldownTicks, long waveCooldownTicks, String lastEventType, boolean caveAmbushesUnlocked
   ) {
   }

   private record MinibossSpec(EntityType<?> entityType, String displayName, double healthMultiplier, double damageMultiplier) {
   }

   private enum OneBlockEventType {
      SUPPLY_CHEST,
      ANIMAL_PAIR,
      MINING_CACHE,
      CAVE_AMBUSH,
      WANDERING_TRADER,
      METEOR;
   }

   private record PendingMeteorImpact(UUID playerId, BlockPos pos, long startGameTime, long impactGameTime) {
   }

   private record PendingMonsterWave(UUID playerId, BlockPos centerPos, OneBlockPhase phase, long spawnGameTime, int mobCount) {
   }

   public record SetupResult(ServerLevel level, BlockPos centerPos, BlockPos spawnPos) {
   }

   private enum ThemedChestType {
      FARMING("Farming Chest"),
      BUILDING("Building Chest"),
      MINING("Mining Chest"),
      COMBAT("Combat Chest"),
      MOB_DROP("Mob Drop Chest"),
      NETHER("Nether Chest"),
      END("End Chest"),
      ENDGAME_RESOURCE("Endgame Resource Chest");

      private final String displayName;

      ThemedChestType(String displayName) {
         this.displayName = displayName;
      }

      private String displayName() {
         return this.displayName;
      }
   }

   private record TradeOffer(Item buyItem, int buyCount, Item sellItem, int sellCount, int maxUses) {
   }
}
