package com.craftbound.oneblock;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = "craftbound_oneblock", bus = Bus.MOD)
public final class OneBlockNetworking {
   private OneBlockNetworking() {
   }

   @SubscribeEvent
   public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToServer(
         OneBlockNetworking.OpenStatsMenuPayload.TYPE, OneBlockNetworking.OpenStatsMenuPayload.STREAM_CODEC, OneBlockNetworking::handleOpenStatsMenu
      );
      registrar.playToServer(
         OneBlockNetworking.UpdatePreferencesPayload.TYPE,
         OneBlockNetworking.UpdatePreferencesPayload.STREAM_CODEC,
         OneBlockNetworking::handleUpdatePreferences
      );
      registrar.playToServer(OneBlockNetworking.ClaimPerkPayload.TYPE, OneBlockNetworking.ClaimPerkPayload.STREAM_CODEC, OneBlockNetworking::handleClaimPerk);
      registrar.playToServer(OneBlockNetworking.SelectAuraPayload.TYPE, OneBlockNetworking.SelectAuraPayload.STREAM_CODEC, OneBlockNetworking::handleSelectAura);
   }

   private static void handleOpenStatsMenu(OneBlockNetworking.OpenStatsMenuPayload payload, IPayloadContext context) {
      if (context.player() instanceof ServerPlayer serverPlayer) {
         serverPlayer.openMenu(
            new SimpleMenuProvider(
               (containerId, playerInventory, player) -> new OneBlockStatsMenu(containerId, playerInventory, serverPlayer),
               Component.literal("OneBlock Progress")
            )
         );
         OneBlockEventLog.sendSync(serverPlayer, OneBlockSavedData.get(serverPlayer.serverLevel()));
      }
   }

   private static void handleUpdatePreferences(OneBlockNetworking.UpdatePreferencesPayload payload, IPayloadContext context) {
      if (context.player() instanceof ServerPlayer serverPlayer) {
         OneBlockPlayerPreferences.update(serverPlayer, payload.particlesEnabled(), payload.soundsEnabled(), payload.announcementsEnabled());
      }
   }

   private static void handleClaimPerk(OneBlockNetworking.ClaimPerkPayload payload, IPayloadContext context) {
      if (context.player() instanceof ServerPlayer serverPlayer) {
         try {
            OneBlockPerk perk = OneBlockPerk.valueOf(payload.perkId());
            OneBlockPerks.claimPerk(serverPlayer, OneBlockSavedData.get(serverPlayer.serverLevel()), perk);
         } catch (IllegalArgumentException var4) {
         }
      }
   }

   private static void handleSelectAura(OneBlockNetworking.SelectAuraPayload payload, IPayloadContext context) {
      if (context.player() instanceof ServerPlayer serverPlayer) {
         try {
            OneBlockAura aura = OneBlockAura.valueOf(payload.auraId());
            OneBlockSavedData data = OneBlockSavedData.get(serverPlayer.serverLevel());
            if (aura.isUnlocked(data)) {
               data.setSelectedAuraId(aura.name());
            }
         } catch (IllegalArgumentException var5) {
         }
      }
   }

   public record ClaimPerkPayload(String perkId) implements CustomPacketPayload {
      public static final Type<OneBlockNetworking.ClaimPerkPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "claim_perk"));
      public static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.ClaimPerkPayload> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, OneBlockNetworking.ClaimPerkPayload::perkId, OneBlockNetworking.ClaimPerkPayload::new
      );

      public Type<OneBlockNetworking.ClaimPerkPayload> type() {
         return TYPE;
      }
   }

   public record EventLogSyncPayload(List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> entries) implements CustomPacketPayload {
      public static final Type<OneBlockNetworking.EventLogSyncPayload> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "event_log_sync")
      );
      private static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.EventLogSyncPayload.LogEntryData> ENTRY_STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8,
         OneBlockNetworking.EventLogSyncPayload.LogEntryData::type,
         ByteBufCodecs.STRING_UTF8,
         OneBlockNetworking.EventLogSyncPayload.LogEntryData::message,
         ByteBufCodecs.VAR_LONG,
         OneBlockNetworking.EventLogSyncPayload.LogEntryData::generatedCount,
         OneBlockNetworking.EventLogSyncPayload.LogEntryData::new
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.EventLogSyncPayload> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.collection(ArrayList::new, ENTRY_STREAM_CODEC),
         OneBlockNetworking.EventLogSyncPayload::entries,
         OneBlockNetworking.EventLogSyncPayload::new
      );

      public Type<OneBlockNetworking.EventLogSyncPayload> type() {
         return TYPE;
      }

      public record LogEntryData(String type, String message, long generatedCount) {
      }
   }

   public record OpenStatsMenuPayload() implements CustomPacketPayload {
      public static final Type<OneBlockNetworking.OpenStatsMenuPayload> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "open_stats_menu")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.OpenStatsMenuPayload> STREAM_CODEC = StreamCodec.unit(
         new OneBlockNetworking.OpenStatsMenuPayload()
      );

      public Type<OneBlockNetworking.OpenStatsMenuPayload> type() {
         return TYPE;
      }
   }

   public record SelectAuraPayload(String auraId) implements CustomPacketPayload {
      public static final Type<OneBlockNetworking.SelectAuraPayload> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "select_aura")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.SelectAuraPayload> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.STRING_UTF8, OneBlockNetworking.SelectAuraPayload::auraId, OneBlockNetworking.SelectAuraPayload::new
      );

      public Type<OneBlockNetworking.SelectAuraPayload> type() {
         return TYPE;
      }
   }

   public record UpdatePreferencesPayload(boolean particlesEnabled, boolean soundsEnabled, boolean announcementsEnabled) implements CustomPacketPayload {
      public static final Type<OneBlockNetworking.UpdatePreferencesPayload> TYPE = new Type(
         ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "update_preferences")
      );
      public static final StreamCodec<RegistryFriendlyByteBuf, OneBlockNetworking.UpdatePreferencesPayload> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.BOOL,
         OneBlockNetworking.UpdatePreferencesPayload::particlesEnabled,
         ByteBufCodecs.BOOL,
         OneBlockNetworking.UpdatePreferencesPayload::soundsEnabled,
         ByteBufCodecs.BOOL,
         OneBlockNetworking.UpdatePreferencesPayload::announcementsEnabled,
         OneBlockNetworking.UpdatePreferencesPayload::new
      );

      public Type<OneBlockNetworking.UpdatePreferencesPayload> type() {
         return TYPE;
      }
   }
}
