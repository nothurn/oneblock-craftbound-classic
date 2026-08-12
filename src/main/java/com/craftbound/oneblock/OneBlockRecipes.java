package com.craftbound.oneblock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class OneBlockRecipes {
   private static final Map<OneBlockPhase, List<ResourceLocation>> PHASE_RECIPES = Map.ofEntries(
      Map.entry(OneBlockPhase.FOREST_AND_FARMING, recipes("composter", "beehive", "cake")),
      Map.entry(OneBlockPhase.STONE_CAVES, recipes("shield", "bucket")),
      Map.entry(OneBlockPhase.DEEP_CAVES, recipes("enchanting_table")),
      Map.entry(OneBlockPhase.DESERT_AND_OCEAN, recipes("conduit", "tnt")),
      Map.entry(OneBlockPhase.SNOW_AND_TAIGA, recipes("campfire", "lantern")),
      Map.entry(OneBlockPhase.JUNGLE_AND_SWAMP, recipes("brush")),
      Map.entry(OneBlockPhase.DUNGEON, recipes("crossbow", "target")),
      Map.entry(OneBlockPhase.NETHER, recipes("soul_campfire", "respawn_anchor")),
      Map.entry(OneBlockPhase.END, recipes("shulker_box")),
      Map.entry(OneBlockPhase.ENDGAME, recipes("beacon"))
   );

   private OneBlockRecipes() {
   }

   private static List<ResourceLocation> recipes(String... names) {
      List<ResourceLocation> locations = new ArrayList<>();

      for (String name : names) {
         locations.add(ResourceLocation.withDefaultNamespace(name));
      }

      return locations;
   }

   public static void onPhaseReached(ServerPlayer player, OneBlockPhase phase) {
      List<ResourceLocation> recipeIds = PHASE_RECIPES.get(phase);
      if (recipeIds != null && !recipeIds.isEmpty()) {
         player.awardRecipesByKey(recipeIds);
      }
   }
}
