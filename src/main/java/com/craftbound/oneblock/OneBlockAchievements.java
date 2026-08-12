package com.craftbound.oneblock;

import net.minecraft.server.level.ServerPlayer;

public final class OneBlockAchievements {
   private static final long UNTOUCHABLE_THRESHOLD = 5000L;
   private static final int MINIBOSS_HUNTER_THRESHOLD = 3;

   private OneBlockAchievements() {
   }

   public static void onPhaseReached(ServerPlayer player, OneBlockSavedData data, OneBlockPhase phase) {
      OneBlockAchievement.forPhase(phase).ifPresent(achievement -> grant(player, data, achievement));
   }

   public static void onBlockGenerated(ServerPlayer player, OneBlockSavedData data, long generatedCount) {
      if (generatedCount >= 5000L && data.getDeathCount() == 0) {
         grant(player, data, OneBlockAchievement.UNTOUCHABLE);
      }
   }

   public static void onThemedChestObtained(ServerPlayer player, OneBlockSavedData data, String themeName) {
      data.markChestThemeObtained(themeName);
      if (data.getObtainedChestThemeCount() >= OneBlockCore.THEMED_CHEST_TYPE_COUNT) {
         grant(player, data, OneBlockAchievement.CHEST_COLLECTOR);
      }
   }

   public static void onMinibossDefeated(ServerPlayer player, OneBlockSavedData data) {
      if (data.getMinibossesDefeated() >= 3) {
         grant(player, data, OneBlockAchievement.MINIBOSS_HUNTER);
      }
   }

   private static void grant(ServerPlayer player, OneBlockSavedData data, OneBlockAchievement achievement) {
      if (data.grantAchievement(achievement.name())) {
         OneBlockPresentation.announceAchievement(player, achievement);
      }
   }
}
