package com.craftbound.oneblock;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent.Close;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;

public class OneBlockEvents {
   private final Set<UUID> welcomedPlayers = new HashSet<>();

   @SubscribeEvent
   public void onRegisterCommands(RegisterCommandsEvent event) {
      OneBlockCommands.register(event.getDispatcher());
   }

   @SubscribeEvent
   public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         ServerLevel level = player.serverLevel();
         OneBlockSavedData data = OneBlockSavedData.get(level);
         if (data.getOneBlockPos().isEmpty() && OneBlockCore.isCraftboundVoidWorld(level)) {
            OneBlockCore.SetupResult setup = OneBlockCore.createStarterOneBlock(level, OneBlockCore.DEFAULT_STARTER_CENTER);
            OneBlockCore.movePlayerToSetup(player, setup);
         }

         OneBlockPerks.applyAllPerksToPlayer(player, data);
         if (data.getOneBlockPos().isPresent()) {
            OneBlockAdvancements.awardStart(player);
            this.sendWelcomeMessage(player);
         }
      }
   }

   @SubscribeEvent
   public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         OneBlockPlayerPreferences.clear(player);
      }
   }

   @SubscribeEvent
   public void onPlayerRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         OneBlockPerks.applyAllPerksToPlayer(player, OneBlockSavedData.get(player.serverLevel()));
      }
   }

   @SubscribeEvent
   public void onBlockBreak(BreakEvent event) {
      if (event.getLevel() instanceof ServerLevel level) {
         OneBlockSavedData data = OneBlockSavedData.get(level);
         if (data.isOneBlock(event.getPos())) {
            event.setCanceled(true);
            OneBlockCore.generateNextOneBlock(level, event.getPos(), event.getState(), event.getPlayer(), data);
         }
      }
   }

   @SubscribeEvent
   public void onLevelTick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         OneBlockCore.tickMonsterWaves(level);
         OneBlockCore.tickMeteorImpacts(level);
         long var6 = level.getGameTime();
         OneBlockSavedData data = OneBlockSavedData.get(level);
         data.incrementPlayTicks();
         OneBlockPerks.tickWellFed(level, data);
         OneBlockRemnants.tick(level, data);
         data.getOneBlockPos().ifPresent(pos -> {
            if (var6 % (Long)OneBlockConfig.COOLDOWNS.itemRecoveryIntervalTicks.get() == 0L) {
               OneBlockCore.recoverNearbyItems(level, pos);
            }

            if (var6 % (Long)OneBlockConfig.COOLDOWNS.oneBlockParticleIntervalTicks.get() == 0L) {
               OneBlockCore.spawnOneBlockParticles(level, pos, data);
            }
         });
      }
   }

   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      if (!event.getEntity().level().isClientSide()) {
         if (event.getEntity() instanceof ServerPlayer player) {
            if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
               OneBlockRemnants.captureVoidDeath(player, event);
            }
         } else {
            OneBlockCore.onMinibossDeath(event);
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (!event.getEntity().level().isClientSide() && event.getEntity() instanceof ServerPlayer player) {
         OneBlockSavedData data = OneBlockSavedData.get(player.serverLevel());
         if (data.getOneBlockPos().isPresent()) {
            data.recordDeath();
         }
      }
   }

   @SubscribeEvent
   public void onContainerClose(Close event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getContainer() instanceof ChestMenu chestMenu) {
         ServerLevel level = player.serverLevel();
         OneBlockSavedData data = OneBlockSavedData.get(level);
         Optional theme = data.getActiveRewardChestTheme();
         Optional oneBlockPos = data.getOneBlockPos();
         if (!theme.isEmpty() && !oneBlockPos.isEmpty()) {
            if (level.getBlockEntity((BlockPos)oneBlockPos.get()) instanceof ChestBlockEntity chest && chestMenu.getContainer() == chest) {
               int remainingCount = totalChestItemCount(chest);
               if (remainingCount < data.getActiveRewardChestRemainingCount()) {
                  data.setActiveRewardChestRemainingCount(remainingCount);
                  OneBlockAchievements.onThemedChestObtained(player, data, (String)theme.get());
               }
            }
         }
      }
   }

   private static int totalChestItemCount(ChestBlockEntity chest) {
      int total = 0;

      for (int slot = 0; slot < chest.getContainerSize(); slot++) {
         total += chest.getItem(slot).getCount();
      }

      return total;
   }

   private void sendWelcomeMessage(ServerPlayer player) {
      if (this.welcomedPlayers.add(player.getUUID())) {
         player.connection.send(new ClientboundClearTitlesPacket(true));
         player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
         player.connection
            .send(
               new ClientboundSetTitleTextPacket(
                  Component.literal("Craftbound OneBlock").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD})
               )
            );
         player.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Break the block below you!").withStyle(ChatFormatting.YELLOW)));
         player.sendSystemMessage(
            Component.literal("Loaded ")
               .withStyle(ChatFormatting.GRAY)
               .append(Component.literal("Craftbound OneBlock").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}))
         );
         player.sendSystemMessage(Component.literal("Break the block below you to progress through phases.").withStyle(ChatFormatting.GRAY));
         player.sendSystemMessage(statsCommandMessage());
      }
   }

   private static MutableComponent statsCommandMessage() {
      return Component.literal("Use ")
         .withStyle(ChatFormatting.GRAY)
         .append(Component.literal("/oneblock stats").withStyle(ChatFormatting.AQUA))
         .append(Component.literal(" to view your progress.").withStyle(ChatFormatting.GRAY));
   }
}
