package com.craftbound.oneblock;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;

public final class OneBlockPlayerPreferences {
   private static final Map<UUID, OneBlockPlayerPreferences.Preferences> PREFERENCES = new HashMap<>();

   private OneBlockPlayerPreferences() {
   }

   public static void update(ServerPlayer player, boolean particlesEnabled, boolean soundsEnabled, boolean announcementsEnabled) {
      PREFERENCES.put(player.getUUID(), new OneBlockPlayerPreferences.Preferences(particlesEnabled, soundsEnabled, announcementsEnabled));
   }

   public static void clear(ServerPlayer player) {
      PREFERENCES.remove(player.getUUID());
   }

   public static boolean particlesEnabled(ServerPlayer player) {
      return get(player).particlesEnabled();
   }

   public static boolean soundsEnabled(ServerPlayer player) {
      return get(player).soundsEnabled();
   }

   public static boolean announcementsEnabled(ServerPlayer player) {
      return get(player).announcementsEnabled();
   }

   private static OneBlockPlayerPreferences.Preferences get(ServerPlayer player) {
      return PREFERENCES.getOrDefault(player.getUUID(), OneBlockPlayerPreferences.Preferences.DEFAULT);
   }

   public record Preferences(boolean particlesEnabled, boolean soundsEnabled, boolean announcementsEnabled) {
      private static final OneBlockPlayerPreferences.Preferences DEFAULT = new OneBlockPlayerPreferences.Preferences(true, true, true);
   }
}
