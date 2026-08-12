package com.craftbound.oneblock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;

public final class OneBlockPresentation {
   private OneBlockPresentation() {
   }

   public static void announcePhaseTransition(ServerPlayer player, OneBlockPhase phase, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
         player.connection
            .send(
               new ClientboundSetTitleTextPacket(
                  Component.literal("New phase unlocked").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})
               )
            );
         player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(phase.displayName()).withStyle(ChatFormatting.GREEN)));
         player.sendSystemMessage(
            Component.literal("New phase unlocked: ")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal(phase.displayName()).withStyle(new ChatFormatting[]{ChatFormatting.GREEN, ChatFormatting.BOLD}))
         );
         if (phase == OneBlockPhase.FOREST_AND_FARMING) {
            player.sendSystemMessage(Component.literal("The OneBlock begins to grow.").withStyle(ChatFormatting.GRAY));
         }
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 16, 0.55, 0.3, 0.55, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.1F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.PHASE, "Reached " + phase.displayName());
   }

   public static void announceMilestoneReward(ServerPlayer player, OneBlockMilestone milestone, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      String prefix = "Water Bucket".equals(milestone.displayName()) ? "Milestone reached: " : "Reward unlocked: ";
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal(prefix)
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal(milestone.displayName()).withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Open the chest to claim your reward.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 12, 0.4, 0.25, 0.4, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(
            null,
            pos,
            "Water Bucket".equals(milestone.displayName()) ? SoundEvents.PLAYER_LEVELUP : SoundEvents.EXPERIENCE_ORB_PICKUP,
            SoundSource.PLAYERS,
            0.6F,
            1.25F
         );
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.MILESTONE, milestone.displayName());
   }

   public static void announceMonsterWaveWarning(ServerPlayer player, BlockPos pos, OneBlockPhase phase) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(Component.literal(monsterWaveWarningMessage(phase)).withStyle(ChatFormatting.DARK_GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 12, 0.5, 0.25, 0.5, 0.01);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 0.18F, 0.65F);
      }
   }

   public static void announceMonsterWaveSpawn(ServerPlayer player, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 16, 0.65, 0.3, 0.65, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.ANVIL_HIT, SoundSource.HOSTILE, 0.2F, 0.8F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.WAVE, "Monster wave");
   }

   public static void announceSupplyChestEvent(ServerPlayer player, BlockPos pos, String chestThemeName) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Reward unlocked: ")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal(chestThemeName).withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Open the chest to claim your reward.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 10, 0.35, 0.2, 0.35, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.2F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.CHEST, chestThemeName);
   }

   public static void announceAnimalEvent(ServerPlayer player, BlockPos pos, EntityType<?> animalType) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("A friendly animal appeared from the void.")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal(" (" + animalName(animalType) + ")").withStyle(ChatFormatting.GRAY))
         );
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 8, 0.4, 0.25, 0.4, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, animalSound(animalType), SoundSource.NEUTRAL, 0.55F, 1.0F);
         level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.35F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.ANIMAL, "Animal: " + animalName(animalType));
   }

   private static String animalName(EntityType<?> animalType) {
      if (animalType == EntityType.COW) {
         return "Cow";
      } else if (animalType == EntityType.SHEEP) {
         return "Sheep";
      } else {
         return animalType == EntityType.PIG ? "Pig" : "Chicken";
      }
   }

   private static SoundEvent animalSound(EntityType<?> animalType) {
      if (animalType == EntityType.COW) {
         return SoundEvents.COW_AMBIENT;
      } else if (animalType == EntityType.SHEEP) {
         return SoundEvents.SHEEP_AMBIENT;
      } else {
         return animalType == EntityType.PIG ? SoundEvents.PIG_AMBIENT : SoundEvents.CHICKEN_AMBIENT;
      }
   }

   public static void announceAchievement(ServerPlayer player, OneBlockAchievement achievement) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Achievement unlocked: ")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal(achievement.displayName()).withStyle(new ChatFormatting[]{ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal(achievement.description()).withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.playSound(SoundEvents.PLAYER_LEVELUP, 0.7F, 1.4F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.ACHIEVEMENT, achievement.displayName());
   }

   public static void announceMiningCacheEvent(ServerPlayer player, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Reward unlocked: ")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal("Mining Cache").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Useful cave supplies surfaced from the OneBlock.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 10, 0.45, 0.2, 0.45, 0.01);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 0.9F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.CHEST, "Mining Cache");
   }

   public static void announceTraderEvent(ServerPlayer player, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(Component.literal("A Wandering Trader has appeared nearby!").withStyle(ChatFormatting.GOLD));
         player.sendSystemMessage(Component.literal("Trade with them before they wander off.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 10, 0.4, 0.3, 0.4, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.NEUTRAL, 0.6F, 1.0F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.TRADER, "Wandering Trader appeared");
   }

   public static void announceMeteorWarning(ServerPlayer player, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(Component.literal("The air begins to tear open above you...").withStyle(ChatFormatting.DARK_PURPLE));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 6, 0.2, 0.15, 0.2, 0.02);
         level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 3, 0.15, 0.1, 0.15, 0.01);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.PORTAL_AMBIENT, SoundSource.AMBIENT, 0.3F, 0.8F);
      }
   }

   public static void announceMeteorImpact(ServerPlayer player, BlockPos pos) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Reward unlocked: ")
               .withStyle(ChatFormatting.GOLD)
               .append(Component.literal("Void Rift").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Rare loot scattered as the rift collapses.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.SQUID_INK, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 16, 0.4, 0.25, 0.4, 0.0);
         level.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 20, 0.4, 0.25, 0.4, 0.0);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 0.6F, 0.7F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.METEOR, "Void Rift impact");
   }

   public static void announceMinibossEvent(ServerPlayer player, BlockPos pos, String name) {
      ServerLevel level = player.serverLevel();
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("A miniboss has appeared: ")
               .withStyle(ChatFormatting.DARK_RED)
               .append(Component.literal(name).withStyle(new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Defeat it for a guaranteed reward.").withStyle(ChatFormatting.GRAY));
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         level.sendParticles(ParticleTypes.ANGRY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 14, 0.4, 0.3, 0.4, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         level.playSound(null, pos, SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.6F, 0.9F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.MINIBOSS, "Miniboss: " + name);
   }

   public static void announcePerkPointEarned(ServerPlayer player, int unspentPoints) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Perk Point earned! ")
               .withStyle(new ChatFormatting[]{ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD})
               .append(Component.literal("(" + unspentPoints + " unspent)").withStyle(ChatFormatting.GRAY))
         );
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.PERK, "Earned a Perk Point");
   }

   public static void announcePerkClaimed(ServerPlayer player, OneBlockPerk perk, int newTier) {
      String tierSuffix = " (Tier " + newTier + "/" + perk.maxTier() + ")";
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Perk unlocked: ")
               .withStyle(ChatFormatting.LIGHT_PURPLE)
               .append(Component.literal(perk.displayName()).withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}))
               .append(Component.literal(tierSuffix).withStyle(ChatFormatting.GRAY))
         );
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.5F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.PERK, "Claimed perk: " + perk.displayName() + tierSuffix);
   }

   public static void announceRemnantCreated(ServerPlayer player, BlockPos pos, int itemCount) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Your soul remnant fell into the void.").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.ITALIC})
         );
         player.sendSystemMessage(
            Component.literal("Travel to " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + " to recover it before it decays.")
               .withStyle(ChatFormatting.GRAY)
         );
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.serverLevel().playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.55F, 1.25F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.REMNANT, "Soul remnant created (" + itemCount + " items)");
   }

   public static void announceRemnantDecayStage(ServerPlayer player, int stage, String stageDescription) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Your soul remnant is fading. ")
               .withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.ITALIC})
               .append(Component.literal(stageDescription).withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}))
         );
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.serverLevel().playSound(null, player.blockPosition(), (SoundEvent)SoundEvents.AMBIENT_CAVE.value(), SoundSource.PLAYERS, 0.4F, 0.7F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.REMNANT, "Remnant decay stage " + stage + ": " + stageDescription);
   }

   public static void announceRemnantRecovered(ServerPlayer player, int itemCount) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("You reclaimed your soul remnant.").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.ITALIC})
         );
      }

      if (OneBlockPlayerPreferences.particlesEnabled(player)) {
         player.serverLevel().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 16, 0.35, 0.35, 0.35, 0.02);
      }

      if (OneBlockPlayerPreferences.soundsEnabled(player)) {
         player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.45F, 1.4F);
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.REMNANT, "Recovered soul remnant (" + itemCount + " items)");
   }

   public static void announceRemnantExpired(ServerPlayer player) {
      if (OneBlockPlayerPreferences.announcementsEnabled(player)) {
         player.sendSystemMessage(
            Component.literal("Your soul remnant has crumbled into the void. It's gone.")
               .withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC})
         );
      }

      OneBlockEventLog.log(player, OneBlockLogEntry.LogType.REMNANT, "Soul remnant expired - contents lost");
   }

   private static String monsterWaveWarningMessage(OneBlockPhase phase) {
      return switch (phase) {
         case NETHER -> "A Nether ambush is approaching...";
         case END, ENDGAME -> "An End ambush is approaching...";
         case DUNGEON -> "A dungeon ambush is approaching...";
         default -> "A cave wave is approaching...";
      };
   }
}
