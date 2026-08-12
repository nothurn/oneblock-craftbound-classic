package com.craftbound.oneblock;

import java.util.Optional;

public enum OneBlockAchievement {
   REACH_STARTER(OneBlockPhase.STARTER, "Fresh Start", "Reach the Starter phase."),
   REACH_FOREST_AND_FARMING(OneBlockPhase.FOREST_AND_FARMING, "Green Thumb", "Reach the Forest & Farming phase."),
   REACH_STONE_CAVES(OneBlockPhase.STONE_CAVES, "Rock Bottom", "Reach the Stone Caves phase."),
   REACH_DEEP_CAVES(OneBlockPhase.DEEP_CAVES, "Deeper Still", "Reach the Deep Caves phase."),
   REACH_DESERT_AND_OCEAN(OneBlockPhase.DESERT_AND_OCEAN, "Sun and Salt", "Reach the Desert & Ocean phase."),
   REACH_SNOW_AND_TAIGA(OneBlockPhase.SNOW_AND_TAIGA, "Cold Snap", "Reach the Snow & Taiga phase."),
   REACH_JUNGLE_AND_SWAMP(OneBlockPhase.JUNGLE_AND_SWAMP, "Into the Mire", "Reach the Jungle & Swamp phase."),
   REACH_DUNGEON(OneBlockPhase.DUNGEON, "Delver", "Reach the Dungeon phase."),
   REACH_NETHER(OneBlockPhase.NETHER, "Playing with Fire", "Reach the Nether phase."),
   REACH_END(OneBlockPhase.END, "Beyond the Void", "Reach the End phase."),
   REACH_ENDGAME(OneBlockPhase.ENDGAME, "OneBlock Master", "Reach Endgame - you've mastered Craftbound OneBlock."),
   UNTOUCHABLE(null, "Untouchable", "Reach 5000 generated blocks without dying."),
   CHEST_COLLECTOR(null, "Chest Collector", "Obtain a reward from every themed chest type."),
   MINIBOSS_HUNTER(null, "Miniboss Hunter", "Defeat 3 minibosses.");

   private final OneBlockPhase phase;
   private final String displayName;
   private final String description;

   OneBlockAchievement(OneBlockPhase phase, String displayName, String description) {
      this.phase = phase;
      this.displayName = displayName;
      this.description = description;
   }

   public Optional<OneBlockPhase> phase() {
      return Optional.ofNullable(this.phase);
   }

   public String displayName() {
      return this.displayName;
   }

   public String description() {
      return this.description;
   }

   public static Optional<OneBlockAchievement> forPhase(OneBlockPhase phase) {
      for (OneBlockAchievement achievement : values()) {
         if (achievement.phase == phase) {
            return Optional.of(achievement);
         }
      }

      return Optional.empty();
   }
}
