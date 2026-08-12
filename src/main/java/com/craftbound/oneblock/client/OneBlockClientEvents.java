package com.craftbound.oneblock.client;

import com.craftbound.oneblock.OneBlockClientConfig;
import com.craftbound.oneblock.OneBlockNetworking;
import com.craftbound.oneblock.OneBlockWorldPresets;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = "craftbound_oneblock", value = Dist.CLIENT)
public final class OneBlockClientEvents {
   private static final Set<CreateWorldScreen> DEFAULTED_SCREENS = Collections.newSetFromMap(new WeakHashMap<>());

   private OneBlockClientEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      while (OneBlockKeyBindings.OPEN_STATS_MENU.consumeClick()) {
         if (Minecraft.getInstance().player != null) {
            PacketDistributor.sendToServer(new OneBlockNetworking.OpenStatsMenuPayload(), new CustomPacketPayload[0]);
         }
      }
   }

   @SubscribeEvent
   public static void onLoggingIn(LoggingIn event) {
      sendCurrentPreferences();
   }

   public static void sendCurrentPreferences() {
      PacketDistributor.sendToServer(
         new OneBlockNetworking.UpdatePreferencesPayload(
            (Boolean)OneBlockClientConfig.PARTICLE_EFFECTS_ENABLED.get(),
            (Boolean)OneBlockClientConfig.SOUND_EFFECTS_ENABLED.get(),
            (Boolean)OneBlockClientConfig.ANNOUNCEMENT_POPUPS_ENABLED.get()
         ),
         new CustomPacketPayload[0]
      );
   }

   @SubscribeEvent
   public static void onCreateWorldScreenInit(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) {
      if (event.getScreen() instanceof CreateWorldScreen screen && DEFAULTED_SCREENS.add(screen)) {
         WorldCreationUiState uiState = screen.getUiState();
         if (uiState.getSeed().isEmpty() && isPreset(uiState.getWorldType(), WorldPresets.NORMAL)) {
            findCraftboundPreset(uiState).ifPresent(uiState::setWorldType);
         }
      }
   }

   private static Optional<WorldTypeEntry> findCraftboundPreset(WorldCreationUiState uiState) {
      return uiState.getNormalPresetList().stream().filter(entry -> isPreset(entry, OneBlockWorldPresets.CRAFTBOUND_ONEBLOCK)).findFirst();
   }

   private static boolean isPreset(WorldTypeEntry entry, ResourceKey<WorldPreset> presetKey) {
      Holder<WorldPreset> preset = entry.preset();
      return preset != null && preset.unwrapKey().filter(presetKey::equals).isPresent();
   }
}
