package com.craftbound.oneblock;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class OneBlockMenus {
   public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, "craftbound_oneblock");
   public static final DeferredHolder<MenuType<?>, MenuType<OneBlockStatsMenu>> STATS_MENU = MENU_TYPES.register(
      "stats", () -> new MenuType(OneBlockStatsMenu::new, FeatureFlags.VANILLA_SET)
   );

   private OneBlockMenus() {
   }
}
