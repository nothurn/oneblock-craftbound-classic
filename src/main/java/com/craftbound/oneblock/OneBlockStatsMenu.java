package com.craftbound.oneblock;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class OneBlockStatsMenu extends AbstractContainerMenu {
   public static final int DATA_PHASE_ORDINAL = 0;
   public static final int DATA_GENERATED_COUNT = 1;
   public static final int DATA_NEXT_MILESTONE_THRESHOLD = 2;
   public static final int DATA_REMNANT_ACTIVE = 3;
   public static final int DATA_DEATH_COUNT = 4;
   public static final int DATA_LIFETIME_GENERATED_COUNT = 5;
   public static final int DATA_LONGEST_NO_DEATH_STREAK = 6;
   public static final int DATA_TOTAL_PLAY_TICKS = 7;
   public static final int DATA_ACHIEVEMENT_BASE = 8;
   public static final int DATA_UNSPENT_PERK_POINTS = 8 + OneBlockAchievement.values().length;
   public static final int DATA_PERK_BASE = DATA_UNSPENT_PERK_POINTS + 1;
   public static final int DATA_SELECTED_AURA_ORDINAL = DATA_PERK_BASE + OneBlockPerk.values().length;
   public static final int DATA_AURA_UNLOCKED_BASE = DATA_SELECTED_AURA_ORDINAL + 1;
   public static final int DATA_COUNT = DATA_AURA_UNLOCKED_BASE + OneBlockAura.values().length;
   private final ContainerData data;

   public OneBlockStatsMenu(int containerId, Inventory playerInventory) {
      this(containerId, new SimpleContainerData(DATA_COUNT));
   }

   public OneBlockStatsMenu(int containerId, Inventory playerInventory, ServerPlayer player) {
      this(containerId, new OneBlockStatsMenu.LiveStatsData(player));
   }

   private OneBlockStatsMenu(int containerId, ContainerData data) {
      super((MenuType)OneBlockMenus.STATS_MENU.get(), containerId);
      checkContainerDataCount(data, DATA_COUNT);
      this.data = data;
      this.addDataSlots(data);
   }

   public int getPhaseOrdinal() {
      return this.data.get(0);
   }

   public long getGeneratedCount() {
      return this.data.get(1);
   }

   public long getNextMilestoneThreshold() {
      return this.data.get(2);
   }

   public boolean isRemnantActive() {
      return this.data.get(3) != 0;
   }

   public int getDeathCount() {
      return this.data.get(4);
   }

   public long getLifetimeGeneratedCount() {
      return this.data.get(5);
   }

   public long getLongestNoDeathStreak() {
      return this.data.get(6);
   }

   public long getTotalPlayTicks() {
      return this.data.get(7);
   }

   public boolean isAchievementComplete(OneBlockAchievement achievement) {
      return this.data.get(8 + achievement.ordinal()) != 0;
   }

   public int getUnspentPerkPoints() {
      return this.data.get(DATA_UNSPENT_PERK_POINTS);
   }

   public int getPerkTier(OneBlockPerk perk) {
      return this.data.get(DATA_PERK_BASE + perk.ordinal());
   }

   public boolean isPerkUnlocked(OneBlockPerk perk) {
      return this.getPerkTier(perk) > 0;
   }

   public boolean isPerkMaxed(OneBlockPerk perk) {
      return this.getPerkTier(perk) >= perk.maxTier();
   }

   public boolean isPerkPrerequisiteMet(OneBlockPerk perk) {
      return perk.prerequisite().map(prerequisite -> this.getPerkTier(prerequisite) >= perk.prerequisiteTier()).orElse(true);
   }

   public int getSelectedAuraOrdinal() {
      return this.data.get(DATA_SELECTED_AURA_ORDINAL);
   }

   public boolean isAuraUnlocked(OneBlockAura aura) {
      return this.data.get(DATA_AURA_UNLOCKED_BASE + aura.ordinal()) != 0;
   }

   public ItemStack quickMoveStack(Player player, int index) {
      return ItemStack.EMPTY;
   }

   public boolean stillValid(Player player) {
      return true;
   }

   private static final class LiveStatsData implements ContainerData {
      private final ServerPlayer player;

      private LiveStatsData(ServerPlayer player) {
         this.player = player;
      }

      public int get(int index) {
         OneBlockSavedData savedData = OneBlockSavedData.get(this.player.serverLevel());
         long generatedCount = savedData.getGeneratedCount();

         return switch (index) {
            case 0 -> OneBlockPhase.forCount(generatedCount).ordinal();
            case 1 -> (int)Math.min(generatedCount, 2147483647L);
            case 2 -> OneBlockMilestone.nextAfter(generatedCount).map(milestone -> (int)Math.min(milestone.threshold(), 2147483647L)).orElse(-1);
            case 3 -> savedData.getActiveVoidRemnantCount(this.player.getUUID()) > 0 ? 1 : 0;
            case 4 -> Math.min(savedData.getDeathCount(), Integer.MAX_VALUE);
            case 5 -> (int)Math.min(savedData.getLifetimeGeneratedCount(), 2147483647L);
            case 6 -> (int)Math.min(savedData.getLongestNoDeathStreak(), 2147483647L);
            case 7 -> (int)Math.min(savedData.getTotalPlayTicks(), 2147483647L);
            default -> {
               if (index == OneBlockStatsMenu.DATA_UNSPENT_PERK_POINTS) {
                  yield Math.min(savedData.getUnspentPerkPoints(), Integer.MAX_VALUE);
               } else if (index == OneBlockStatsMenu.DATA_SELECTED_AURA_ORDINAL) {
                  yield OneBlockAura.resolveSelected(savedData).ordinal();
               } else {
                  int achievementIndex = index - 8;
                  OneBlockAchievement[] achievements = OneBlockAchievement.values();
                  if (achievementIndex >= 0 && achievementIndex < achievements.length) {
                     yield savedData.hasAchievement(achievements[achievementIndex].name()) ? 1 : 0;
                  } else {
                     int perkIndex = index - OneBlockStatsMenu.DATA_PERK_BASE;
                     OneBlockPerk[] perks = OneBlockPerk.values();
                     if (perkIndex >= 0 && perkIndex < perks.length) {
                        yield savedData.getPerkTier(perks[perkIndex].name());
                     } else {
                        int auraIndex = index - OneBlockStatsMenu.DATA_AURA_UNLOCKED_BASE;
                        OneBlockAura[] auras = OneBlockAura.values();
                        yield auraIndex >= 0 && auraIndex < auras.length ? (auras[auraIndex].isUnlocked(savedData) ? 1 : 0) : 0;
                     }
                  }
               }
            }
         };
      }

      public void set(int index, int value) {
      }

      public int getCount() {
         return OneBlockStatsMenu.DATA_COUNT;
      }
   }
}
