package com.craftbound.oneblock;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class OneBlockEventLog {
   private OneBlockEventLog() {
   }

   public static void log(ServerPlayer player, OneBlockLogEntry.LogType type, String message) {
      OneBlockSavedData data = OneBlockSavedData.get(player.serverLevel());
      data.addLogEntry(new OneBlockLogEntry(type, message, data.getGeneratedCount()));
      if (player.containerMenu instanceof OneBlockStatsMenu) {
         sendSync(player, data);
      }
   }

   public static void sendSync(ServerPlayer player, OneBlockSavedData data) {
      List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> entries = new ArrayList<>();

      for (OneBlockLogEntry entry : data.getEventLog()) {
         entries.add(new OneBlockNetworking.EventLogSyncPayload.LogEntryData(entry.type().name(), entry.message(), entry.generatedCountAtTime()));
      }

      PacketDistributor.sendToPlayer(player, new OneBlockNetworking.EventLogSyncPayload(entries), new CustomPacketPayload[0]);
   }
}
