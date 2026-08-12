package com.craftbound.oneblock.client;

import com.craftbound.oneblock.OneBlockNetworking;
import java.util.List;

public final class OneBlockClientEventLog {
   private static List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> entries = List.of();

   private OneBlockClientEventLog() {
   }

   public static void setEntries(List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> newEntries) {
      entries = newEntries;
   }

   public static List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> getEntries() {
      return entries;
   }
}
