package com.craftbound.oneblock;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

public final class OneBlockWorldPresets {
   public static final ResourceKey<WorldPreset> CRAFTBOUND_ONEBLOCK = ResourceKey.create(
      Registries.WORLD_PRESET, ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "craftbound_oneblock")
   );

   private OneBlockWorldPresets() {
   }
}
