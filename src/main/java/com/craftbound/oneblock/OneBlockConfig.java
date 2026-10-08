package com.craftbound.oneblock;

import java.util.EnumMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.LongValue;

public final class OneBlockConfig {
   private static final Builder BUILDER = new Builder();
   public static final OneBlockConfig.PhaseThresholds PHASE_THRESHOLDS = new OneBlockConfig.PhaseThresholds(BUILDER);
   public static final OneBlockConfig.MilestoneThresholds MILESTONE_THRESHOLDS = new OneBlockConfig.MilestoneThresholds(BUILDER);
   public static final OneBlockConfig.EventChances EVENT_CHANCES = new OneBlockConfig.EventChances(BUILDER);
   public static final OneBlockConfig.Cooldowns COOLDOWNS = new OneBlockConfig.Cooldowns(BUILDER);
   public static final OneBlockConfig.BlockCountGates BLOCK_COUNT_GATES = new OneBlockConfig.BlockCountGates(BUILDER);
   public static final OneBlockConfig.RemnantSettings REMNANT_SETTINGS = new OneBlockConfig.RemnantSettings(BUILDER);
   public static final ModConfigSpec SPEC = BUILDER.build();

   private OneBlockConfig() {
   }

   public static final class BlockCountGates {
      public final LongValue minRandomRewardChestCount;
      public final LongValue minPassiveAnimalCount;
      public final LongValue minStrongPassiveAnimalCount;
      public final LongValue passiveAnimalBlockCooldown;
      public final LongValue passiveAnimalFailedBlockCooldown;
      public final LongValue minTraderCount;
      public final LongValue minMeteorCount;
      public final LongValue minibossIntervalCount;

      private BlockCountGates(Builder builder) {
         builder.comment("Gates and cooldowns measured in blocks generated, not game ticks.").push("block_count_gates");
         this.minRandomRewardChestCount = builder.comment("Minimum generated count before random themed reward chests can appear.")
            .defineInRange("min_random_reward_chest_count", 120L, 0L, Long.MAX_VALUE);
         this.minPassiveAnimalCount = builder.comment("Minimum generated count before passive animals can spawn from the OneBlock.")
            .defineInRange("min_passive_animal_count", 150L, 0L, Long.MAX_VALUE);
         this.minStrongPassiveAnimalCount = builder.comment("Minimum generated count before stronger passive animal variety unlocks.")
            .defineInRange("min_strong_passive_animal_count", 250L, 0L, Long.MAX_VALUE);
         this.passiveAnimalBlockCooldown = builder.comment("Blocks generated between successful passive animal spawns.")
            .defineInRange("passive_animal_block_cooldown", 80L, 0L, Long.MAX_VALUE);
         this.passiveAnimalFailedBlockCooldown = builder.comment("Blocks generated before retrying a passive animal spawn after a failed attempt.")
            .defineInRange("passive_animal_failed_block_cooldown", 20L, 0L, Long.MAX_VALUE);
         this.minTraderCount = builder.comment("Minimum generated count before a Wandering Trader event can appear.")
            .defineInRange("min_trader_count", 150L, 0L, Long.MAX_VALUE);
         this.minMeteorCount = builder.comment("Minimum generated count before a Meteor event can appear.")
            .defineInRange("min_meteor_count", 500L, 0L, Long.MAX_VALUE);
         this.minibossIntervalCount = builder.comment("A miniboss encounter triggers every time the generated count crosses a multiple of this value.")
            .defineInRange("miniboss_interval_count", 5000L, 1L, Long.MAX_VALUE);
         builder.pop();
      }
   }

   public static final class Cooldowns {
      public final LongValue postBreakEventCooldownTicks;
      public final LongValue monsterWaveCooldownTicks;
      public final LongValue monsterWaveWarningDelayTicks;
      public final LongValue itemRecoveryIntervalTicks;
      public final LongValue oneBlockParticleIntervalTicks;
      public final LongValue traderDespawnTicks;
      public final LongValue meteorWarningDelayTicks;

      private Cooldowns(Builder builder) {
         builder.comment("Cooldowns and intervals measured in game ticks (20 ticks = 1 second).").push("cooldowns");
         this.postBreakEventCooldownTicks = builder.comment("Minimum ticks between post-break events on the same dimension.")
            .defineInRange("post_break_event_cooldown_ticks", 3000L, 0L, Long.MAX_VALUE);
         this.monsterWaveCooldownTicks = builder.comment("Minimum ticks between monster wave ambushes on the same dimension.")
            .defineInRange("monster_wave_cooldown_ticks", 1800L, 0L, Long.MAX_VALUE);
         this.monsterWaveWarningDelayTicks = builder.comment("Ticks between a monster wave warning and the wave actually spawning.")
            .defineInRange("monster_wave_warning_delay_ticks", 30L, 0L, Long.MAX_VALUE);
         this.itemRecoveryIntervalTicks = builder.comment("How often (in ticks) nearby dropped items are recovered into the OneBlock.")
            .defineInRange("item_recovery_interval_ticks", 5L, 1L, Long.MAX_VALUE);
         this.oneBlockParticleIntervalTicks = builder.comment("How often (in ticks) ambient particles spawn around the OneBlock.")
            .defineInRange("one_block_particle_interval_ticks", 15L, 1L, Long.MAX_VALUE);
         this.traderDespawnTicks = builder.comment("Ticks before an untraded Wandering Trader despawns.")
            .defineInRange("trader_despawn_ticks", 3600L, 0L, Long.MAX_VALUE);
         this.meteorWarningDelayTicks = builder.comment("Ticks between a meteor warning and its impact.")
            .defineInRange("meteor_warning_delay_ticks", 60L, 0L, Long.MAX_VALUE);
         builder.pop();
      }
   }

   public static final class EventChances {
      public final DoubleValue chestChance;
      public final DoubleValue entityChance;
      public final DoubleValue postBreakEventChance;
      public final DoubleValue eliteZombieChance;

      private EventChances(Builder builder) {
         builder.comment("Probability (0.0-1.0) checks for post-break rewards and events.").push("event_chances");
         this.chestChance = builder.comment("Chance a themed reward chest replaces the next block instead of a normal block.")
            .defineInRange("chest_chance", 0.025, 0.0, 1.0);
         this.entityChance = builder.comment("Chance a passive animal/entity spawns near the OneBlock on break.")
            .defineInRange("entity_chance", 0.05, 0.0, 1.0);
         this.postBreakEventChance = builder.comment("Chance a post-break event (supply chest, animal pair, mining cache, cave ambush) triggers.")
            .defineInRange("post_break_event_chance", 0.02, 0.0, 1.0);
         this.eliteZombieChance = builder.comment("Chance a Monster Wave zombie spawns as the rare geared-up Elite Zombie variant instead.")
            .defineInRange("elite_zombie_chance", 0.08, 0.0, 1.0);
         builder.pop();
      }
   }

   public static final class MilestoneThresholds {
      private final Map<OneBlockMilestone, LongValue> values = new EnumMap<>(OneBlockMilestone.class);

      private MilestoneThresholds(Builder builder) {
         builder.comment("Total blocks generated at which each milestone reward chest becomes available.").push("milestone_thresholds");
         this.values
            .put(OneBlockMilestone.BASIC_WOODEN_TOOLS, builder.comment("Starter Tools milestone").defineInRange("basic_wooden_tools", 25L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockMilestone.SAPLING_KIT, builder.comment("Building Supplies milestone").defineInRange("sapling_kit", 50L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockMilestone.WATER_BUCKET, builder.comment("Water Bucket milestone").defineInRange("water_bucket", 100L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.FARMING_STARTER, builder.comment("Farming Supplies milestone").defineInRange("farming_starter", 150L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.STONE_STARTER, builder.comment("Stone Starter Kit milestone").defineInRange("stone_starter", 500L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.ANIMAL_STARTER, builder.comment("Animal Starter Kit milestone").defineInRange("animal_starter", 750L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockMilestone.LAVA_BUCKET, builder.comment("Lava Bucket milestone").defineInRange("lava_bucket", 1000L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.MINING_STARTER, builder.comment("Mining Starter Kit milestone").defineInRange("mining_starter", 1500L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.CAVE_STARTER, builder.comment("Cave Starter Kit milestone").defineInRange("cave_starter", 2000L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.IRON_UTILITY, builder.comment("Iron Utility Kit milestone").defineInRange("iron_utility", 3000L, 0L, Long.MAX_VALUE));
         this.values
            .put(
               OneBlockMilestone.DEEP_CAVE_MINING,
               builder.comment("Deep Cave Mining Kit milestone").defineInRange("deep_cave_mining", 4000L, 0L, Long.MAX_VALUE)
            );
         this.values.put(OneBlockMilestone.DEEP_MINING, builder.comment("Deep Mining Kit milestone").defineInRange("deep_mining", 5000L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.DESERT_OCEAN, builder.comment("Desert/Ocean Kit milestone").defineInRange("desert_ocean", 6500L, 0L, Long.MAX_VALUE));
         this.values
            .put(
               OneBlockMilestone.ADVANCED_RESOURCE,
               builder.comment("Advanced Resource Kit milestone").defineInRange("advanced_resource", 8000L, 0L, Long.MAX_VALUE)
            );
         this.values.put(OneBlockMilestone.SNOW_TAIGA, builder.comment("Snow/Taiga Kit milestone").defineInRange("snow_taiga", 9000L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.JUNGLE_SWAMP, builder.comment("Diamond Starter Kit milestone").defineInRange("jungle_swamp", 12000L, 0L, Long.MAX_VALUE));
         this.values
            .put(
               OneBlockMilestone.DUNGEON_SURVIVAL, builder.comment("Dungeon Prep Kit milestone").defineInRange("dungeon_survival", 15000L, 0L, Long.MAX_VALUE)
            );
         this.values
            .put(OneBlockMilestone.NETHER_STARTER, builder.comment("Nether Resource Kit milestone").defineInRange("nether_starter", 18000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockMilestone.END_STARTER, builder.comment("End Resource Kit milestone").defineInRange("end_starter", 22000L, 0L, Long.MAX_VALUE));
         this.values
            .put(OneBlockMilestone.ENDGAME_REWARD, builder.comment("Endgame Kit milestone").defineInRange("endgame_reward", 28000L, 0L, Long.MAX_VALUE));
         builder.pop();
      }

      public long get(OneBlockMilestone milestone) {
         return (Long)this.values.get(milestone).get();
      }
   }

   public static final class PhaseThresholds {
      private final Map<OneBlockPhase, LongValue> values = new EnumMap<>(OneBlockPhase.class);

      private PhaseThresholds(Builder builder) {
         builder.comment("Total blocks generated at which each phase begins.").push("phase_thresholds");
         this.values
            .put(
               OneBlockPhase.STARTER, builder.comment("Starter phase: first survival block, dirt/wood basics").defineInRange("starter", 0L, 0L, Long.MAX_VALUE)
            );
         this.values
            .put(OneBlockPhase.FOREST_AND_FARMING, builder.comment("Forest & Farming phase").defineInRange("forest_and_farming", 500L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.STONE_CAVES, builder.comment("Stone Caves phase").defineInRange("stone_caves", 2000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.DEEP_CAVES, builder.comment("Deep Caves phase").defineInRange("deep_caves", 4000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.DESERT_AND_OCEAN, builder.comment("Desert & Ocean phase").defineInRange("desert_and_ocean", 6500L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.SNOW_AND_TAIGA, builder.comment("Snow & Taiga phase").defineInRange("snow_and_taiga", 9000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.JUNGLE_AND_SWAMP, builder.comment("Jungle & Swamp phase").defineInRange("jungle_and_swamp", 12000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.DUNGEON, builder.comment("Dungeon phase").defineInRange("dungeon", 15000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.NETHER, builder.comment("Nether phase").defineInRange("nether", 18000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.END, builder.comment("End phase").defineInRange("end", 22000L, 0L, Long.MAX_VALUE));
         this.values.put(OneBlockPhase.ENDGAME, builder.comment("Endgame phase").defineInRange("endgame", 28000L, 0L, Long.MAX_VALUE));
         builder.pop();
      }

      public long get(OneBlockPhase phase) {
         return (Long)this.values.get(phase).get();
      }
   }

   public static final class RemnantSettings {
      public final LongValue decayStage1Ticks;
      public final LongValue decayStage2Ticks;
      public final LongValue decayStage3Ticks;

      private RemnantSettings(Builder builder) {
         builder.comment("Soul Remnant decay timing, measured in game ticks (20 ticks = 1 second) since creation.").push("remnant");
         this.decayStage1Ticks = builder.comment("Ticks after creation before common/replaceable materials (raw blocks, building materials) decay away.")
             .defineInRange("decay_stage_1_ticks", 600L, 1L, Long.MAX_VALUE);
         this.decayStage2Ticks = builder.comment("Ticks after creation before tools and valuables decay away. Must be greater than decay_stage_1_ticks.")
             .defineInRange("decay_stage_2_ticks", 1200L, 1L, Long.MAX_VALUE);
         this.decayStage3Ticks = builder.comment(
               "Ticks after creation before worn armor decays and the marker disappears entirely. Must be greater than decay_stage_2_ticks."
            )
             .defineInRange("decay_stage_3_ticks", 1800L, 1L, Long.MAX_VALUE);
         builder.pop();
      }
   }
}
