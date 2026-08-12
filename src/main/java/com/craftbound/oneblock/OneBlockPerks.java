package com.craftbound.oneblock;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.food.FoodData;

public final class OneBlockPerks {
   private static final Set<OneBlockMilestone> PERK_POINT_MILESTONES = EnumSet.of(
      OneBlockMilestone.STONE_STARTER,
      OneBlockMilestone.MINING_STARTER,
      OneBlockMilestone.IRON_UTILITY,
      OneBlockMilestone.DEEP_MINING,
      OneBlockMilestone.ADVANCED_RESOURCE,
      OneBlockMilestone.JUNGLE_SWAMP,
      OneBlockMilestone.NETHER_STARTER,
      OneBlockMilestone.ENDGAME_REWARD
   );
   private static final double LUCKY_PROSPECTOR_PER_TIER = 0.05;
   private static final long WELL_FED_INTERVAL_TICKS = 100L;
   private static final float WELL_FED_SATURATION_AMOUNT = 0.5F;
   private static final float WELL_FED_SATURATION_CAP = 6.0F;
   private static final float WELL_FED_TIER_2_SATURATION_AMOUNT = 1.0F;
   private static final float WELL_FED_TIER_2_SATURATION_CAP = 8.0F;

   private OneBlockPerks() {
   }

   public static void onMilestoneGranted(ServerPlayer player, OneBlockSavedData data, OneBlockMilestone milestone) {
      if (PERK_POINT_MILESTONES.contains(milestone)) {
         data.addPerkPoint();
         OneBlockPresentation.announcePerkPointEarned(player, data.getUnspentPerkPoints());
      }
   }

   public static int countEarnedMilestonesAtOrBelow(long generatedCount) {
      int count = 0;

      for (OneBlockMilestone milestone : PERK_POINT_MILESTONES) {
         if (generatedCount >= milestone.threshold()) {
            count++;
         }
      }

      return count;
   }

   public static Set<OneBlockMilestone> perkPointMilestones() {
      return PERK_POINT_MILESTONES;
   }

   public static boolean isUnlocked(OneBlockSavedData data, OneBlockPerk perk) {
      return perk.prerequisite().map(prerequisite -> data.getPerkTier(prerequisite.name()) >= perk.prerequisiteTier()).orElse(true);
   }

   public static boolean claimPerk(ServerPlayer player, OneBlockSavedData data, OneBlockPerk perk) {
      if (!isUnlocked(data, perk)) {
         return false;
      }

      int newTier = data.claimNextPerkTier(perk.name(), perk.maxTier());
      if (newTier < 0) {
         return false;
      }

      ServerLevel level = player.serverLevel();

      for (ServerPlayer onlinePlayer : level.getServer().getPlayerList().getPlayers()) {
         if (onlinePlayer.serverLevel() == level) {
            applyPerkEffect(onlinePlayer, perk, newTier);
         }
      }

      OneBlockPresentation.announcePerkClaimed(player, perk, newTier);
      return true;
   }

   public static void applyAllPerksToPlayer(ServerPlayer player, OneBlockSavedData data) {
      for (OneBlockPerk perk : OneBlockPerk.values()) {
         int tier = data.getPerkTier(perk.name());
         if (tier > 0) {
            applyPerkEffect(player, perk, tier);
         }
      }
   }

   public static double chanceMultiplier(OneBlockSavedData data) {
      int tier = data.getPerkTier(OneBlockPerk.LUCKY_PROSPECTOR.name());
      return 1.0 + tier * 0.05;
   }

   public static void tickWellFed(ServerLevel level, OneBlockSavedData data) {
      int tier = data.getPerkTier(OneBlockPerk.WELL_FED.name());
      if (tier > 0 && level.getGameTime() % 100L == 0L) {
         float amount = tier >= 2 ? 1.0F : 0.5F;
         float cap = tier >= 2 ? 8.0F : 6.0F;

         for (ServerPlayer player : level.players()) {
            FoodData foodData = player.getFoodData();
            if (foodData.getSaturationLevel() < cap) {
               foodData.setSaturation(Math.min(cap, foodData.getSaturationLevel() + amount));
            }
         }
      }
   }

   private static void applyPerkEffect(ServerPlayer player, OneBlockPerk perk, int tier) {
      switch (perk) {
         case SWIFT_STRIDES:
            applyAttributeModifier(player, Attributes.MOVEMENT_SPEED, perk, Operation.ADD_MULTIPLIED_TOTAL, tier * 0.02);
            break;
         case EFFICIENT_MINER:
            applyAttributeModifier(player, Attributes.BLOCK_BREAK_SPEED, perk, Operation.ADD_MULTIPLIED_TOTAL, tier * 0.05);
            break;
         case THICK_SKIN:
            applyAttributeModifier(player, Attributes.MAX_HEALTH, perk, Operation.ADD_VALUE, tier * 2.0);
            break;
         case FEATHERFALL:
            applyAttributeModifier(player, Attributes.FALL_DAMAGE_MULTIPLIER, perk, Operation.ADD_MULTIPLIED_TOTAL, tier * -0.1);
            break;
         case COMBAT_TRAINING:
            applyAttributeModifier(player, Attributes.ATTACK_DAMAGE, perk, Operation.ADD_MULTIPLIED_TOTAL, tier * 0.05);
            break;
         case EXTENDED_REACH:
            applyAttributeModifier(player, Attributes.BLOCK_INTERACTION_RANGE, perk, Operation.ADD_VALUE, tier * 0.5);
            break;
         case IRON_LUNGS:
            applyAttributeModifier(player, Attributes.OXYGEN_BONUS, perk, Operation.ADD_MULTIPLIED_TOTAL, tier * 0.1);
         case LUCKY_PROSPECTOR:
         case WELL_FED:
      }
   }

   private static void applyAttributeModifier(ServerPlayer player, Holder<Attribute> attribute, OneBlockPerk perk, Operation operation, double amount) {
      AttributeInstance instance = player.getAttribute(attribute);
      if (instance != null) {
         instance.addOrReplacePermanentModifier(new AttributeModifier(perkModifierId(perk), amount, operation));
      }
   }

   private static ResourceLocation perkModifierId(OneBlockPerk perk) {
      return ResourceLocation.fromNamespaceAndPath("craftbound_oneblock", "perk_" + perk.name().toLowerCase(Locale.ROOT));
   }
}
