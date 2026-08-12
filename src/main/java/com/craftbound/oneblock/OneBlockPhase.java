package com.craftbound.oneblock;

import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public enum OneBlockPhase {
   STARTER(
      "Starter",
      0L,
      "first survival block, dirt, grass, wood basics",
      new Block[]{
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.OAK_LOG,
         Blocks.OAK_PLANKS,
         Blocks.OAK_LEAVES,
         Blocks.OAK_LEAVES,
         Blocks.CRAFTING_TABLE,
         Blocks.CRAFTING_TABLE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.STICK, 2, 6),
         loot(Items.APPLE, 1, 3),
         loot(Items.BREAD, 1, 2),
         loot(Items.WHEAT_SEEDS, 2, 6),
         loot(Items.OAK_SAPLING, 1, 2),
         loot(Items.BIRCH_SAPLING, 1, 2),
         loot(Items.SPRUCE_SAPLING, 1, 2),
         loot(Items.BONE_MEAL, 2, 6),
         loot(Items.WOODEN_PICKAXE, 1, 1),
         loot(Items.WOODEN_AXE, 1, 1),
         loot(Items.WOODEN_SHOVEL, 1, 1)
      },
      new EntityType[]{EntityType.CHICKEN, EntityType.COW, EntityType.SHEEP, EntityType.PIG}
   ),
   FOREST_AND_FARMING(
      "Forest & Farming",
      500L,
      "wood, food, farming, animals, basic overworld survival",
      new Block[]{
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.DIRT,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.GRASS_BLOCK,
         Blocks.OAK_LOG,
         Blocks.OAK_PLANKS,
         Blocks.HAY_BLOCK,
         Blocks.HAY_BLOCK
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.WHEAT_SEEDS, 3, 8),
         loot(Items.CARROT, 2, 5),
         loot(Items.POTATO, 2, 5),
         loot(Items.BREAD, 1, 3),
         loot(Items.BONE_MEAL, 2, 6),
         loot(Items.OAK_SAPLING, 1, 2),
         loot(Items.BIRCH_SAPLING, 1, 2),
         loot(Items.SPRUCE_SAPLING, 1, 2),
         loot(Items.JUNGLE_SAPLING, 1, 2),
         loot(Items.ACACIA_SAPLING, 1, 2),
         loot(Items.DARK_OAK_SAPLING, 1, 2)
      },
      new EntityType[]{EntityType.CHICKEN, EntityType.COW, EntityType.SHEEP, EntityType.PIG, EntityType.BEE}
   ),
   STONE_CAVES(
      "Stone Caves",
      2000L,
      "stone, cobblestone, coal, copper, iron, early deepslate introduction",
      new Block[]{
         Blocks.STONE,
         Blocks.STONE,
         Blocks.STONE,
         Blocks.COBBLESTONE,
         Blocks.COBBLESTONE,
         Blocks.ANDESITE,
         Blocks.GRANITE,
         Blocks.DIORITE,
         Blocks.TUFF,
         Blocks.COAL_ORE,
         Blocks.COAL_ORE,
         Blocks.COPPER_ORE,
         Blocks.COPPER_ORE,
         Blocks.IRON_ORE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.TORCH, 4, 12),
         loot(Items.TORCH, 4, 12),
         loot(Items.COAL, 2, 6),
         loot(Items.COAL, 2, 6),
         loot(Items.STICK, 2, 6),
         loot(Items.RAW_COPPER, 2, 6),
         loot(Items.RAW_IRON, 1, 3),
         loot(Items.RAW_IRON, 1, 3),
         loot(Items.IRON_NUGGET, 3, 9),
         loot(Items.STONE_PICKAXE, 1, 1),
         loot(Items.BREAD, 1, 3),
         loot(Items.SHIELD, 1, 1)
      },
      new EntityType[]{EntityType.SPIDER, EntityType.SPIDER, EntityType.ZOMBIE, EntityType.SKELETON, EntityType.BAT}
   ),
   DEEP_CAVES(
      "Deep Caves",
      4000L,
      "deepslate, ores, underground mobs, rare diamonds",
      new Block[]{
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE,
         Blocks.COBBLED_DEEPSLATE,
         Blocks.COBBLED_DEEPSLATE,
         Blocks.COBBLED_DEEPSLATE,
         Blocks.TUFF,
         Blocks.TUFF,
         Blocks.DEEPSLATE_COAL_ORE,
         Blocks.DEEPSLATE_COAL_ORE,
         Blocks.DEEPSLATE_IRON_ORE,
         Blocks.DEEPSLATE_IRON_ORE,
         Blocks.DEEPSLATE_COPPER_ORE,
         Blocks.DEEPSLATE_COPPER_ORE,
         Blocks.DEEPSLATE_GOLD_ORE,
         Blocks.DEEPSLATE_REDSTONE_ORE,
         Blocks.DEEPSLATE_LAPIS_ORE,
         Blocks.DEEPSLATE_DIAMOND_ORE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.TORCH, 6, 16),
         loot(Items.TORCH, 6, 16),
         loot(Items.COAL, 3, 8),
         loot(Items.COAL, 3, 8),
         loot(Items.RAW_IRON, 1, 4),
         loot(Items.RAW_IRON, 1, 4),
         loot(Items.RAW_COPPER, 2, 6),
         loot(Items.IRON_INGOT, 1, 3),
         loot(Items.GOLD_INGOT, 1, 3),
         loot(Items.REDSTONE, 2, 8),
         loot(Items.LAPIS_LAZULI, 2, 6),
         loot(Items.IRON_PICKAXE, 1, 1),
         loot(Items.SHIELD, 1, 1)
      },
      new EntityType[]{EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.BAT}
   ),
   DESERT_AND_OCEAN(
      "Desert & Ocean",
      6500L,
      "sandstone, clay, prismarine-style loot, safe desert and ocean rewards",
      new Block[]{
         Blocks.SANDSTONE,
         Blocks.SANDSTONE,
         Blocks.CUT_SANDSTONE,
         Blocks.CHISELED_SANDSTONE,
         Blocks.RED_SANDSTONE,
         Blocks.CUT_RED_SANDSTONE,
         Blocks.TERRACOTTA,
         Blocks.SMOOTH_SANDSTONE,
         Blocks.PRISMARINE,
         Blocks.PRISMARINE_BRICKS,
         Blocks.DARK_PRISMARINE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.CLAY_BALL, 4, 12),
         loot(Items.PRISMARINE_SHARD, 2, 6),
         loot(Items.PRISMARINE_CRYSTALS, 1, 4),
         loot(Items.KELP, 3, 8),
         loot(Items.COOKED_COD, 1, 4),
         loot(Items.CACTUS, 1, 4)
      },
      new EntityType[]{EntityType.HUSK, EntityType.DROWNED, EntityType.TURTLE}
   ),
   SNOW_AND_TAIGA(
      "Snow & Taiga",
      9000L,
      "spruce, snow blocks, ice, packed ice, cold biome mobs",
      new Block[]{
         Blocks.SPRUCE_LOG,
         Blocks.PODZOL,
         Blocks.COARSE_DIRT,
         Blocks.SNOW_BLOCK,
         Blocks.SNOW_BLOCK,
         Blocks.ICE,
         Blocks.ICE,
         Blocks.PACKED_ICE,
         Blocks.BLUE_ICE,
         Blocks.MOSSY_COBBLESTONE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.SPRUCE_SAPLING, 1, 3),
         loot(Items.SNOWBALL, 4, 12),
         loot(Items.SWEET_BERRIES, 2, 6),
         loot(Items.COOKED_RABBIT, 1, 3),
         loot(Items.BONE_MEAL, 2, 6)
      },
      new EntityType[]{EntityType.RABBIT, EntityType.FOX, EntityType.WOLF, EntityType.STRAY}
   ),
   JUNGLE_AND_SWAMP(
      "Jungle & Swamp",
      12000L,
      "jungle logs, vines, mud, mangrove-style blocks, frogs and slimes",
      new Block[]{
         Blocks.JUNGLE_LOG,
         Blocks.MUD,
         Blocks.MUD,
         Blocks.PACKED_MUD,
         Blocks.MUD_BRICKS,
         Blocks.MANGROVE_LOG,
         Blocks.MANGROVE_ROOTS,
         Blocks.MANGROVE_ROOTS,
         Blocks.ROOTED_DIRT,
         Blocks.SLIME_BLOCK,
         Blocks.SLIME_BLOCK
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.JUNGLE_SAPLING, 1, 3),
         loot(Items.MANGROVE_PROPAGULE, 1, 2),
         loot(Items.SLIME_BALL, 2, 6),
         loot(Items.VINE, 2, 6),
         loot(Items.COCOA_BEANS, 2, 6),
         loot(Items.BONE_MEAL, 2, 6)
      },
      new EntityType[]{EntityType.FROG, EntityType.SLIME, EntityType.CHICKEN}
   ),
   DUNGEON(
      "Dungeon",
      15000L,
      "hostile mobs, mossy blocks, stronger loot",
      new Block[]{
         Blocks.MOSSY_COBBLESTONE,
         Blocks.MOSSY_COBBLESTONE,
         Blocks.MOSSY_STONE_BRICKS,
         Blocks.CRACKED_STONE_BRICKS,
         Blocks.CHISELED_STONE_BRICKS,
         Blocks.STONE_BRICKS,
         Blocks.COBWEB,
         Blocks.IRON_ORE,
         Blocks.GOLD_ORE,
         Blocks.REDSTONE_ORE,
         Blocks.LAPIS_ORE
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.TORCH, 8, 20),
         loot(Items.ARROW, 8, 24),
         loot(Items.BREAD, 2, 5),
         loot(Items.IRON_INGOT, 1, 4),
         loot(Items.GOLD_INGOT, 1, 3),
         loot(Items.SHIELD, 1, 1),
         loot(Items.BOW, 1, 1)
      },
      new EntityType[]{EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CAVE_SPIDER}
   ),
   NETHER(
      "Nether",
      18000L,
      "netherrack, basalt, blackstone, quartz, glowstone, nether mobs",
      new Block[]{
         Blocks.NETHERRACK,
         Blocks.NETHERRACK,
         Blocks.NETHERRACK,
         Blocks.BASALT,
         Blocks.BASALT,
         Blocks.BLACKSTONE,
         Blocks.SOUL_SOIL,
         Blocks.NETHER_QUARTZ_ORE,
         Blocks.NETHER_GOLD_ORE,
         Blocks.GLOWSTONE,
         Blocks.MAGMA_BLOCK
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.GOLD_NUGGET, 4, 12),
         loot(Items.QUARTZ, 2, 8),
         loot(Items.GLOWSTONE_DUST, 2, 6),
         loot(Items.MAGMA_CREAM, 1, 3),
         loot(Items.BLAZE_POWDER, 1, 2)
      },
      new EntityType[]{EntityType.ZOMBIFIED_PIGLIN, EntityType.ZOMBIFIED_PIGLIN, EntityType.MAGMA_CUBE, EntityType.MAGMA_CUBE, EntityType.BLAZE}
   ),
   END(
      "End",
      22000L,
      "end stone, obsidian, purpur, chorus fruit, endermen",
      new Block[]{
         Blocks.END_STONE,
         Blocks.END_STONE,
         Blocks.END_STONE,
         Blocks.END_STONE_BRICKS,
         Blocks.OBSIDIAN,
         Blocks.OBSIDIAN,
         Blocks.PURPUR_BLOCK,
         Blocks.PURPUR_BLOCK,
         Blocks.PURPUR_BLOCK,
         Blocks.AMETHYST_BLOCK,
         Blocks.PURPUR_PILLAR
      },
      new OneBlockPhase.LootEntry[]{loot(Items.ENDER_PEARL, 1, 3), loot(Items.CHORUS_FRUIT, 2, 6), loot(Items.AMETHYST_SHARD, 2, 6), loot(Items.ARROW, 6, 18)},
      new EntityType[]{EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.SHULKER}
   ),
   ENDGAME(
      "Endgame",
      28000L,
      "rare rewards, late-game ores, resilient building blocks",
      new Block[]{
         Blocks.OBSIDIAN,
         Blocks.OBSIDIAN,
         Blocks.CRYING_OBSIDIAN,
         Blocks.AMETHYST_BLOCK,
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE,
         Blocks.DEEPSLATE_REDSTONE_ORE,
         Blocks.DEEPSLATE_LAPIS_ORE,
         Blocks.DEEPSLATE_GOLD_ORE,
         Blocks.DEEPSLATE_DIAMOND_ORE,
         Blocks.EMERALD_ORE,
         Blocks.ANCIENT_DEBRIS
      },
      new OneBlockPhase.LootEntry[]{
         loot(Items.DIAMOND, 1, 2),
         loot(Items.EMERALD, 1, 3),
         loot(Items.ANCIENT_DEBRIS, 1, 1),
         loot(Items.ENDER_PEARL, 2, 5),
         loot(Items.GOLD_INGOT, 2, 6),
         loot(Items.EXPERIENCE_BOTTLE, 2, 8)
      },
      new EntityType[]{EntityType.ENDERMAN, EntityType.ENDERMAN, EntityType.SHULKER, EntityType.WITHER_SKELETON}
   );

   private final String displayName;
   private final long startCount;
   private final String theme;
   private final Block[] blocks;
   private final OneBlockPhase.LootEntry[] lootEntries;
   private final EntityType<?>[] entityTypes;

   OneBlockPhase(String displayName, long startCount, String theme, Block[] blocks, OneBlockPhase.LootEntry[] lootEntries, EntityType<?>[] entityTypes) {
      this.displayName = displayName;
      this.startCount = startCount;
      this.theme = theme;
      this.blocks = blocks;
      this.lootEntries = lootEntries;
      this.entityTypes = entityTypes;
   }

   public static OneBlockPhase forCount(long generatedCount) {
      OneBlockPhase currentPhase = STARTER;

      for (OneBlockPhase phase : values()) {
         if (generatedCount >= phase.startCount()) {
            currentPhase = phase;
         }
      }

      return currentPhase;
   }

   public static Optional<OneBlockPhase> nextAfter(long generatedCount) {
      for (OneBlockPhase phase : values()) {
         if (phase.startCount() > generatedCount) {
            return Optional.of(phase);
         }
      }

      return Optional.empty();
   }

   public String displayName() {
      return this.displayName;
   }

   public long startCount() {
      return OneBlockConfig.PHASE_THRESHOLDS.get(this);
   }

   public String theme() {
      return this.theme;
   }

   public Block[] blocks() {
      return this.blocks;
   }

   public OneBlockPhase.LootEntry[] lootEntries() {
      return this.lootEntries;
   }

   public EntityType<?>[] entityTypes() {
      return this.entityTypes;
   }

   public static OneBlockPhase.LootEntry loot(Item item, int minCount, int maxCount) {
      return new OneBlockPhase.LootEntry(item, minCount, maxCount);
   }

   public record LootEntry(Item item, int minCount, int maxCount) {
   }
}
