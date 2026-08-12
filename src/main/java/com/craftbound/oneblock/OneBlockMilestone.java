package com.craftbound.oneblock;

import java.util.Optional;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public enum OneBlockMilestone {
   BASIC_WOODEN_TOOLS(
      "Starter Tools",
      25L,
      new OneBlockPhase.LootEntry[]{loot(Items.WOODEN_PICKAXE, 1, 1), loot(Items.WOODEN_AXE, 1, 1), loot(Items.WOODEN_SHOVEL, 1, 1), loot(Items.BREAD, 2, 3)}
   ),
   SAPLING_KIT(
      "Building Supplies",
      50L,
      new OneBlockPhase.LootEntry[]{
         loot(Blocks.MOSS_BLOCK.asItem(), 4, 8),
         loot(Blocks.BRICKS.asItem(), 4, 8),
         loot(Blocks.GLASS.asItem(), 6, 10),
         loot(Blocks.DIRT.asItem(), 8, 12),
         loot(Items.TORCH, 4, 6),
         loot(Blocks.GRASS_BLOCK.asItem(), 1, 1)
      }
   ),
   WATER_BUCKET(
      "Water Bucket", 100L, new OneBlockPhase.LootEntry[]{loot(Items.WATER_BUCKET, 1, 1), loot(Blocks.DIRT.asItem(), 6, 10), loot(Items.WHEAT_SEEDS, 2, 4)}
   ),
   FARMING_STARTER(
      "Farming Supplies",
      150L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.WHEAT_SEEDS, 3, 6),
         loot(Items.POTATO, 1, 3),
         loot(Items.BONE_MEAL, 2, 4),
         loot(Items.WOODEN_HOE, 1, 1),
         loot(Items.PUMPKIN_SEEDS, 2, 4),
         loot(Items.BREAD, 1, 2),
         loot(Blocks.DIRT.asItem(), 6, 10)
      }
   ),
   STONE_STARTER(
      "Stone Starter Kit",
      500L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.STONE_PICKAXE, 1, 1),
         loot(Items.STONE_AXE, 1, 1),
         loot(Items.STONE_SHOVEL, 1, 1),
         loot(Blocks.COBBLESTONE.asItem(), 16, 32),
         loot(Items.COAL, 4, 10),
         loot(Items.TORCH, 8, 16)
      }
   ),
   ANIMAL_STARTER(
      "Animal Starter Kit",
      750L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.WHEAT, 8, 16),
         loot(Blocks.HAY_BLOCK.asItem(), 1, 3),
         loot(Blocks.OAK_FENCE.asItem(), 8, 16),
         loot(Items.LEAD, 1, 2),
         loot(Items.APPLE, 2, 5),
         loot(Items.BONE_MEAL, 4, 8)
      }
   ),
   LAVA_BUCKET(
      "Lava Bucket",
      1000L,
      new OneBlockPhase.LootEntry[]{loot(Items.LAVA_BUCKET, 1, 1), loot(Blocks.COBBLESTONE.asItem(), 24, 48), loot(Items.IRON_INGOT, 2, 4)}
   ),
   MINING_STARTER(
      "Mining Starter Kit",
      1500L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.COAL, 8, 16), loot(Items.TORCH, 16, 32), loot(Items.RAW_IRON, 4, 8), loot(Items.STONE_PICKAXE, 1, 1), loot(Items.BREAD, 4, 8)
      }
   ),
   CAVE_STARTER(
      "Cave Starter Kit",
      2000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_PICKAXE, 1, 1), loot(Items.TORCH, 16, 32), loot(Items.COAL, 8, 16), loot(Items.RAW_IRON, 4, 8), loot(Items.RAW_COPPER, 6, 12)
      }
   ),
   IRON_UTILITY(
      "Iron Utility Kit",
      3000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_INGOT, 4, 8), loot(Items.SHIELD, 1, 1), loot(Items.BUCKET, 1, 1), loot(Items.TORCH, 16, 32), loot(Items.COAL, 4, 10)
      }
   ),
   DEEP_CAVE_MINING(
      "Deep Cave Mining Kit",
      4000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_PICKAXE, 1, 1),
         loot(Items.TORCH, 24, 40),
         loot(Items.RAW_IRON, 8, 14),
         loot(Items.RAW_COPPER, 8, 16),
         loot(Items.REDSTONE, 6, 16),
         loot(Items.DIAMOND, 1, 1)
      }
   ),
   DEEP_MINING(
      "Deep Mining Kit",
      5000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_INGOT, 4, 8),
         loot(Items.GOLD_INGOT, 2, 5),
         loot(Items.REDSTONE, 8, 18),
         loot(Items.LAPIS_LAZULI, 6, 14),
         loot(Items.IRON_PICKAXE, 1, 1)
      }
   ),
   DESERT_OCEAN(
      "Desert/Ocean Kit",
      6500L,
      new OneBlockPhase.LootEntry[]{
         loot(Blocks.SANDSTONE.asItem(), 12, 24),
         loot(Items.CLAY_BALL, 8, 16),
         loot(Items.PRISMARINE_SHARD, 4, 10),
         loot(Items.PRISMARINE_CRYSTALS, 2, 6),
         loot(Items.COOKED_COD, 4, 8),
         loot(Items.KELP, 8, 16)
      }
   ),
   ADVANCED_RESOURCE(
      "Advanced Resource Kit",
      8000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_INGOT, 8, 16),
         loot(Items.GOLD_INGOT, 4, 8),
         loot(Items.REDSTONE, 12, 24),
         loot(Items.LAPIS_LAZULI, 8, 16),
         loot(Items.COAL, 12, 24),
         loot(Items.TORCH, 24, 48)
      }
   ),
   SNOW_TAIGA(
      "Snow/Taiga Kit",
      9000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.SNOWBALL, 8, 16), loot(Blocks.PACKED_ICE.asItem(), 4, 8), loot(Items.SWEET_BERRIES, 4, 8), loot(Items.COOKED_RABBIT, 2, 5)
      }
   ),
   JUNGLE_SWAMP(
      "Diamond Starter Kit",
      12000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.DIAMOND, 2, 4),
         loot(Items.IRON_INGOT, 8, 14),
         loot(Items.REDSTONE, 12, 24),
         loot(Items.LAPIS_LAZULI, 8, 16),
         loot(Items.COOKED_BEEF, 4, 8),
         loot(Items.BREAD, 6, 12)
      }
   ),
   DUNGEON_SURVIVAL(
      "Dungeon Prep Kit",
      15000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.IRON_SWORD, 1, 1),
         loot(Items.SHIELD, 1, 1),
         loot(Items.ARROW, 24, 48),
         loot(Items.TORCH, 24, 48),
         loot(Items.BREAD, 6, 12),
         loot(Items.IRON_INGOT, 4, 8),
         loot(Items.GOLDEN_APPLE, 1, 1)
      }
   ),
   NETHER_STARTER(
      "Nether Resource Kit",
      18000L,
      new OneBlockPhase.LootEntry[]{
         loot(Blocks.OBSIDIAN.asItem(), 6, 10),
         loot(Items.FLINT_AND_STEEL, 1, 1),
         loot(Items.GOLD_INGOT, 6, 12),
         loot(Items.QUARTZ, 8, 18),
         loot(Items.GLOWSTONE_DUST, 6, 14),
         loot(Items.MAGMA_CREAM, 2, 5),
         loot(Items.COOKED_PORKCHOP, 4, 8)
      }
   ),
   END_STARTER(
      "End Resource Kit",
      22000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.ENDER_PEARL, 6, 10),
         loot(Items.BLAZE_POWDER, 3, 6),
         loot(Items.CHORUS_FRUIT, 6, 12),
         loot(Items.ARROW, 32, 64),
         loot(Items.PHANTOM_MEMBRANE, 2, 4),
         loot(Items.COOKED_BEEF, 4, 8)
      }
   ),
   ENDGAME_REWARD(
      "Endgame Kit",
      28000L,
      new OneBlockPhase.LootEntry[]{
         loot(Items.DIAMOND, 6, 10),
         loot(Items.EMERALD, 8, 16),
         loot(Items.EXPERIENCE_BOTTLE, 12, 24),
         loot(Items.GOLDEN_APPLE, 1, 2),
         loot(Items.ANCIENT_DEBRIS, 1, 2),
         loot(Items.REDSTONE, 16, 32)
      }
   );

   private final String displayName;
   private final long threshold;
   private final OneBlockPhase.LootEntry[] lootEntries;

   OneBlockMilestone(String displayName, long threshold, OneBlockPhase.LootEntry[] lootEntries) {
      this.displayName = displayName;
      this.threshold = threshold;
      this.lootEntries = lootEntries;
   }

   public static Optional<OneBlockMilestone> at(long generatedCount) {
      for (OneBlockMilestone milestone : values()) {
         if (milestone.threshold() == generatedCount) {
            return Optional.of(milestone);
         }
      }

      return Optional.empty();
   }

   public static Optional<OneBlockMilestone> nextAfter(long generatedCount) {
      for (OneBlockMilestone milestone : values()) {
         if (milestone.threshold() > generatedCount) {
            return Optional.of(milestone);
         }
      }

      return Optional.empty();
   }

   public String displayName() {
      return this.displayName;
   }

   public long threshold() {
      return OneBlockConfig.MILESTONE_THRESHOLDS.get(this);
   }

   public OneBlockPhase.LootEntry[] lootEntries() {
      return this.lootEntries;
   }

   private static OneBlockPhase.LootEntry loot(Item item, int minCount, int maxCount) {
      return OneBlockPhase.loot(item, minCount, maxCount);
   }
}
