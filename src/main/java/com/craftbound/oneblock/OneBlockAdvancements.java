package com.craftbound.oneblock;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class OneBlockAdvancements {
   private static final String DONE_CRITERION = "done";
   private static final ResourceLocation START = id("root");
   private static final ResourceLocation FIRST_BREAK = id("first_break");
   private static final ResourceLocation BASIC_TOOLS = id("basic_tools");
   private static final ResourceLocation WATER_SECURED = id("water_secured");
   private static final ResourceLocation FOREST_AND_FARMING = id("forest_and_farming");
   private static final ResourceLocation LAVA_SECURED = id("lava_secured");
   private static final ResourceLocation STONE_CAVES = id("stone_caves");
   private static final ResourceLocation NETHER_REACHED = id("nether_reached");
   private static final ResourceLocation END_BEGINS = id("end_begins");
   private static final ResourceLocation ENDGAME = id("endgame");

   private OneBlockAdvancements() {
   }

   public static void awardStart(ServerPlayer player) {
      award(player, START);
   }

   public static void awardGeneratedCount(ServerPlayer player, long generatedCount) {
      awardStart(player);
      if (generatedCount == 1L) {
         award(player, FIRST_BREAK);
      } else if (generatedCount == 25L) {
         award(player, BASIC_TOOLS);
      } else if (generatedCount == 100L) {
         award(player, WATER_SECURED);
      } else if (generatedCount == 500L) {
         award(player, FOREST_AND_FARMING);
      } else if (generatedCount == 1000L) {
         award(player, LAVA_SECURED);
      } else if (generatedCount == 2000L) {
         award(player, STONE_CAVES);
      } else if (generatedCount == 18000L) {
         award(player, NETHER_REACHED);
      } else if (generatedCount == 22000L) {
         award(player, END_BEGINS);
      } else if (generatedCount == 28000L) {
         award(player, ENDGAME);
      }
   }

   private static void award(ServerPlayer player, ResourceLocation id) {
      AdvancementHolder advancement = player.server.getAdvancements().get(id);
      if (advancement != null) {
         player.getAdvancements().award(advancement, "done");
      }
   }

   private static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", path);
   }
}
