package com.craftbound.oneblock;

import java.util.Optional;

public enum OneBlockPerk {
   SWIFT_STRIDES("Swift Strides", 4, null, 0),
   THICK_SKIN("Thick Skin", 2, null, 0),
   EFFICIENT_MINER("Efficient Miner", 4, null, 0),
   FEATHERFALL("Featherfall", 4, SWIFT_STRIDES, 2),
   COMBAT_TRAINING("Combat Training", 2, THICK_SKIN, 1),
   WELL_FED("Well Fed", 2, THICK_SKIN, 1),
   EXTENDED_REACH("Extended Reach", 2, EFFICIENT_MINER, 2),
   IRON_LUNGS("Iron Lungs", 3, FEATHERFALL, 2),
   LUCKY_PROSPECTOR("Lucky Prospector", 4, EXTENDED_REACH, 2);

   private final String displayName;
   private final int maxTier;
   private final OneBlockPerk prerequisite;
   private final int prerequisiteTier;

   OneBlockPerk(String displayName, int maxTier, OneBlockPerk prerequisite, int prerequisiteTier) {
      this.displayName = displayName;
      this.maxTier = maxTier;
      this.prerequisite = prerequisite;
      this.prerequisiteTier = prerequisiteTier;
   }

   public String displayName() {
      return this.displayName;
   }

   public int maxTier() {
      return this.maxTier;
   }

   public Optional<OneBlockPerk> prerequisite() {
      return Optional.ofNullable(this.prerequisite);
   }

   public int prerequisiteTier() {
      return this.prerequisiteTier;
   }

   public String tierDescription(int tier) {
      return switch (this) {
         case SWIFT_STRIDES -> "Movement speed +" + tier * 2 + "%.";
         case THICK_SKIN -> "+" + tier + " max heart" + (tier == 1 ? "" : "s") + ".";
         case EFFICIENT_MINER -> "Block-break speed +" + tier * 5 + "%.";
         case FEATHERFALL -> "Fall damage -" + tier * 10 + "%.";
         case COMBAT_TRAINING -> "Attack damage +" + tier * 5 + "%.";
         case WELL_FED -> tier >= 2 ? "Restores saturation twice as fast, up to a higher cap." : "Periodically restores a small amount of saturation.";
         case EXTENDED_REACH -> "Block interaction range +" + formatHalfBlocks(tier) + " blocks.";
         case IRON_LUNGS -> "Oxygen bonus +" + tier * 10 + "% (longer underwater breath).";
         case LUCKY_PROSPECTOR -> "+" + tier * 5 + "% chance on reward chest, entity, and post-break event rolls.";
      };
   }

   private static String formatHalfBlocks(int tier) {
      double value = tier * 0.5;
      return value == Math.floor(value) ? String.valueOf((int)value) : String.valueOf(value);
   }
}
