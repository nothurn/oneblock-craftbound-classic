package com.craftbound.oneblock.client;

import com.craftbound.oneblock.OneBlockMenus;
import com.craftbound.oneblock.OneBlockNetworking;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "craftbound_oneblock", bus = Bus.MOD, value = Dist.CLIENT)
public final class OneBlockKeyBindings {
   public static final KeyMapping OPEN_STATS_MENU = new KeyMapping("key.craftbound_oneblock.open_stats", Type.KEYSYM, 79, "key.categories.craftbound_oneblock");

   private OneBlockKeyBindings() {
   }

   @SubscribeEvent
   public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
      event.register(OPEN_STATS_MENU);
   }

   @SubscribeEvent
   public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)OneBlockMenus.STATS_MENU.get(), OneBlockStatsScreen::new);
   }

   @SubscribeEvent
   public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(
         OneBlockNetworking.EventLogSyncPayload.TYPE, OneBlockNetworking.EventLogSyncPayload.STREAM_CODEC, OneBlockKeyBindings::handleEventLogSync
      );
   }

   private static void handleEventLogSync(OneBlockNetworking.EventLogSyncPayload payload, IPayloadContext context) {
      OneBlockClientEventLog.setEntries(payload.entries());
   }
}
