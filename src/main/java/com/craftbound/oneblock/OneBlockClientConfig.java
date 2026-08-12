package com.craftbound.oneblock;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;

public final class OneBlockClientConfig {
   private static final Builder BUILDER = new Builder();
   public static final BooleanValue PARTICLE_EFFECTS_ENABLED = BUILDER.comment("Whether to show OneBlock's ambient/event particle effects.")
      .define("particle_effects_enabled", true);
   public static final BooleanValue SOUND_EFFECTS_ENABLED = BUILDER.comment("Whether to play OneBlock's event sound effects.")
      .define("sound_effects_enabled", true);
   public static final BooleanValue ANNOUNCEMENT_POPUPS_ENABLED = BUILDER.comment("Whether to show chat announcements for milestones/achievements/events.")
      .define("announcement_popups_enabled", true);
   public static final ModConfigSpec SPEC = BUILDER.build();

   private OneBlockClientConfig() {
   }

   static {
      BUILDER.comment("Client-side display preferences for Craftbound OneBlock.").push("display_preferences");
      BUILDER.pop();
   }
}
