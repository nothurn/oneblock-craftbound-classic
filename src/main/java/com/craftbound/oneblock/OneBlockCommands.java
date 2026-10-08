package com.craftbound.oneblock;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class OneBlockCommands {
   private static final int OPERATOR_PERMISSION_LEVEL = 2;

   private OneBlockCommands() {
   }

   public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                          "oneblock"
                                       )
                                       .executes(context -> showHelp((CommandSourceStack)context.getSource())))
                                    .then(Commands.literal("help").executes(context -> showHelp((CommandSourceStack)context.getSource()))))
                                 .then(Commands.literal("stats").executes(context -> showStats((CommandSourceStack)context.getSource()))))
                              .then(Commands.literal("next").executes(context -> showNext((CommandSourceStack)context.getSource()))))
                           .then(Commands.literal("phase").executes(context -> showPhase((CommandSourceStack)context.getSource()))))
                        .then(Commands.literal("remnant").executes(context -> showRemnant((CommandSourceStack)context.getSource()))))
                     .then(Commands.literal("set").executes(context -> setPosition((CommandSourceStack)context.getSource()))))
                  .then(Commands.literal("create").executes(context -> createStarterSetup((CommandSourceStack)context.getSource()))))
               .then(Commands.literal("reset").executes(context -> resetStats((CommandSourceStack)context.getSource()))))
            .then(
               ((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                             "debug"
                                          )
                                          .executes(context -> requireOperator((CommandSourceStack)context.getSource())))
                                       .then(
                                          Commands.literal("setcount")
                                             .then(
                                                Commands.argument("amount", LongArgumentType.longArg(0L))
                                                   .executes(
                                                      context -> debugSetCount(
                                                         (CommandSourceStack)context.getSource(), LongArgumentType.getLong(context, "amount")
                                                      )
                                                   )
                                             )
                                       ))
                                    .then(Commands.literal("nextphase").executes(context -> debugNextPhase((CommandSourceStack)context.getSource()))))
                                 .then(Commands.literal("nextmilestone").executes(context -> debugNextMilestone((CommandSourceStack)context.getSource()))))
                              .then(Commands.literal("events").executes(context -> debugEvents((CommandSourceStack)context.getSource()))))
                           .then(
                              ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("remnant")
                                       .then(Commands.literal("status").executes(context -> debugRemnantStatus((CommandSourceStack)context.getSource()))))
                                    .then(Commands.literal("create").executes(context -> debugRemnantCreate((CommandSourceStack)context.getSource()))))
                                 .then(Commands.literal("clear").executes(context -> debugRemnantClear((CommandSourceStack)context.getSource())))
                           ))
                        .then(Commands.literal("forcechest").executes(context -> debugForceChest((CommandSourceStack)context.getSource()))))
                     .then(
                        Commands.literal("startercraft")
                           .then(
                              Commands.argument("draws", IntegerArgumentType.integer(1, 1000))
                                 .executes(
                                    context -> debugStarterCraftingTest(
                                       (CommandSourceStack)context.getSource(), IntegerArgumentType.getInteger(context, "draws")
                                    )
                                 )
                           )
                     ))
                  .then(
                     ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("trigger")
                              .then(Commands.literal("trader").executes(context -> debugTriggerTrader((CommandSourceStack)context.getSource()))))
                           .then(Commands.literal("meteor").executes(context -> debugTriggerMeteor((CommandSourceStack)context.getSource()))))
                        .then(Commands.literal("miniboss").executes(context -> debugTriggerMiniboss((CommandSourceStack)context.getSource())))
                  )
            )
      );
   }

   private static int showHelp(CommandSourceStack source) {
      source.sendSuccess(
         () -> Component.literal("CraftBound OneBlock Commands").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), false
      );
      source.sendSuccess(() -> commandHelpLine("/oneblock help", "Show commands"), false);
      source.sendSuccess(() -> commandHelpLine("/oneblock stats", "Show progress"), false);
      source.sendSuccess(() -> commandHelpLine("/oneblock next", "Show what comes next"), false);
      source.sendSuccess(() -> commandHelpLine("/oneblock phase", "Show phase progress"), false);
      source.sendSuccess(() -> commandHelpLine("/oneblock remnant", "Show soul remnant status"), false);
      if (source.hasPermission(2)) {
         source.sendSuccess(() -> commandHelpLine("/oneblock create", "Create the OneBlock setup"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock set", "Set the OneBlock position"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock reset", "Reset OneBlock progress"), false);
         source.sendSuccess(() -> Component.literal("Debug Commands").withStyle(new ChatFormatting[]{ChatFormatting.DARK_GRAY, ChatFormatting.BOLD}), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug setcount <amount>", "Set progress for testing"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug nextphase", "Prepare the next phase test"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug nextmilestone", "Prepare the next milestone test"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug events", "Show event balancing info"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug remnant status", "Show remnant debug info"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug remnant create", "Create a test remnant"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug remnant clear", "Clear your test remnant"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug forcechest", "Force a phase loot chest"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug startercraft <draws>", "Test the Starter Crafting Table cap"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug trigger trader", "Force-spawn a Wandering Trader"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug trigger meteor", "Force-schedule a meteor impact"), false);
         source.sendSuccess(() -> commandHelpLine("/oneblock debug trigger miniboss", "Force-spawn a miniboss"), false);
      }

      return 1;
   }

   private static int showStats(CommandSourceStack source) {
      long generatedCount = OneBlockSavedData.get(source.getLevel()).getGeneratedCount();
      OneBlockPhase phase = OneBlockPhase.forCount(generatedCount);
      source.sendSuccess(() -> Component.literal("CraftBound OneBlock").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), false);
      source.sendSuccess(() -> statLine("Blocks generated: ", Component.literal(Long.toString(generatedCount)).withStyle(ChatFormatting.YELLOW)), false);
      source.sendSuccess(() -> statLine("Current phase: ", Component.literal(phase.displayName()).withStyle(ChatFormatting.GREEN)), false);
      source.sendSuccess(() -> nextPhaseMessage(generatedCount), false);
      source.sendSuccess(() -> nextMilestoneMessage(generatedCount), false);
      return 1;
   }

   private static int showNext(CommandSourceStack source) {
      long generatedCount = OneBlockSavedData.get(source.getLevel()).getGeneratedCount();
      OneBlockPhase phase = OneBlockPhase.forCount(generatedCount);
      Optional<OneBlockPhase> nextPhase = OneBlockPhase.nextAfter(generatedCount);
      Optional<OneBlockMilestone> nextMilestone = OneBlockMilestone.nextAfter(generatedCount);
      source.sendSuccess(
         () -> Component.literal("CraftBound OneBlock - Next Steps").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), false
      );
      source.sendSuccess(() -> statLine("Current phase: ", Component.literal(phase.displayName()).withStyle(ChatFormatting.GREEN)), false);
      source.sendSuccess(() -> statLine("Blocks: ", Component.literal(Long.toString(generatedCount)).withStyle(ChatFormatting.YELLOW)), false);
      source.sendSuccess(() -> nextMilestoneProgressMessage(generatedCount, nextMilestone), false);
      source.sendSuccess(() -> nextPhaseProgressMessage(generatedCount, nextPhase), false);
      source.sendSuccess(
         () -> statLine("Upcoming resources: ", Component.literal(upcomingResources(nextPhase.orElse(phase))).withStyle(ChatFormatting.AQUA)), false
      );
      source.sendSuccess(() -> possibleEventsMessage(generatedCount), false);
      return 1;
   }

   private static int showPhase(CommandSourceStack source) {
      long generatedCount = OneBlockSavedData.get(source.getLevel()).getGeneratedCount();
      OneBlockPhase phase = OneBlockPhase.forCount(generatedCount);
      source.sendSuccess(() -> Component.literal("Current phase: " + phase.displayName()), false);
      source.sendSuccess(() -> Component.literal("Theme: " + phase.theme()), false);
      source.sendSuccess(() -> nextPhaseMessage(generatedCount), false);
      return 1;
   }

   private static int showRemnant(CommandSourceStack source) {
      source.sendSuccess(() -> Component.literal("Soul Remnant").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}), false);
      if (source.getEntity() instanceof ServerPlayer player) {
         Optional<OneBlockSavedData.VoidRemnant> remnant = OneBlockRemnants.getPlayerRemnant(player);
         if (remnant.isEmpty()) {
            source.sendSuccess(() -> statLine("Status: ", Component.literal("none").withStyle(ChatFormatting.GRAY)), false);
            return 1;
         } else {
            OneBlockSavedData.VoidRemnant value = remnant.get();
            source.sendSuccess(() -> statLine("Status: ", Component.literal("active").withStyle(ChatFormatting.AQUA)), false);
            source.sendSuccess(() -> statLine("Active remnants: ", Component.literal(Integer.toString(OneBlockRemnants.getPlayerRemnantCount(player))).withStyle(ChatFormatting.YELLOW)), false);
            source.sendSuccess(
               () -> statLine(
                  "Location: ", Component.literal(value.pos().getX() + ", " + value.pos().getY() + ", " + value.pos().getZ()).withStyle(ChatFormatting.YELLOW)
               ),
               false
            );
            source.sendSuccess(() -> statLine("Stored items: ", Component.literal(Integer.toString(value.itemCount())).withStyle(ChatFormatting.YELLOW)), false);
            source.sendSuccess(() -> statLine("Decay stage: ", Component.literal(value.decayStage() + "/3").withStyle(ChatFormatting.YELLOW)), false);
            source.sendSuccess(() -> statLine("Time remaining: ", Component.literal(OneBlockRemnants.remainingSeconds(value) + "s").withStyle(ChatFormatting.RED)), false);
            source.sendSuccess(() -> statLine("Recovery: ", Component.literal("Just get close to its location.").withStyle(ChatFormatting.GREEN)), false);
            return 1;
         }
      } else {
         int activeRemnants = OneBlockSavedData.get(source.getLevel()).getActiveVoidRemnantCount();
         source.sendSuccess(() -> statLine("Active remnants: ", Component.literal(Integer.toString(activeRemnants)).withStyle(ChatFormatting.YELLOW)), false);
         return 1;
      }
   }

   private static int requireOperator(CommandSourceStack source) {
      return hasOperatorPermission(source) ? 1 : 0;
   }

   private static boolean hasOperatorPermission(CommandSourceStack source) {
      if (source.hasPermission(2)) {
         return true;
      }

      source.sendFailure(Component.literal("You do not have permission to use this command."));
      return false;
   }

   private static int setPosition(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         ServerPlayer player = source.getPlayerOrException();
         HitResult hitResult = player.pick(player.blockInteractionRange(), 0.0F, false);
         if (hitResult instanceof BlockHitResult blockHitResult && hitResult.getType() == Type.BLOCK) {
            BlockPos pos = blockHitResult.getBlockPos();
            ServerLevel level = source.getLevel();
            boolean replacedUnsafeBlock = OneBlockCore.ensureSafeActiveBlock(level, pos);
            OneBlockSavedData.get(level).setOneBlockPos(pos);
            source.sendSuccess(
               () -> Component.literal(
                  "OneBlock position set to "
                     + pos.getX()
                     + ", "
                     + pos.getY()
                     + ", "
                     + pos.getZ()
                     + "."
                     + (replacedUnsafeBlock ? " Replaced unsupported falling block with dirt." : "")
               ),
               true
            );
            return 1;
         } else {
            source.sendFailure(Component.literal("Look at a block to set the OneBlock position."));
            return 0;
         }
      }
   }

   private static int createStarterSetup(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      ServerPlayer player = source.getPlayerOrException();
      ServerLevel level = source.getLevel();
      BlockPos center = OneBlockCore.getManualStarterCenter(player);
      OneBlockCore.SetupResult setup = OneBlockCore.createStarterOneBlock(level, center);
      OneBlockCore.movePlayerToSetup(player, setup);
      OneBlockAdvancements.awardStart(player);
      source.sendSuccess(
         () -> Component.literal("Created Craftbound OneBlock start at " + center.getX() + ", " + center.getY() + ", " + center.getZ() + "."), true
      );
      return 1;
   }

   private static int resetStats(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      OneBlockSavedData.get(source.getLevel()).resetGeneratedCount();
      source.sendSuccess(() -> Component.literal("Generated OneBlock count reset."), true);
      return 1;
   }

   private static int debugSetCount(CommandSourceStack source, long amount) {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      OneBlockSavedData.get(source.getLevel()).setGeneratedCount(amount);
      source.sendSuccess(() -> Component.literal("Generated OneBlock count set to " + amount + "."), true);
      return 1;
   }

   private static int debugNextPhase(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         OneBlockSavedData data = OneBlockSavedData.get(source.getLevel());
         long generatedCount = data.getGeneratedCount();
         Optional<OneBlockPhase> nextPhase = OneBlockPhase.nextAfter(generatedCount);
         if (nextPhase.isEmpty()) {
            source.sendFailure(Component.literal("There is no later phase."));
            return 0;
         } else {
            long targetCount = Math.max(0L, nextPhase.get().startCount() - 1L);
            data.setGeneratedCount(targetCount);
            source.sendSuccess(
               () -> Component.literal("Set count to " + targetCount + ". Break the OneBlock to enter " + nextPhase.get().displayName() + "."), true
            );
            return 1;
         }
      }
   }

   private static int debugNextMilestone(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         OneBlockSavedData data = OneBlockSavedData.get(source.getLevel());
         long generatedCount = data.getGeneratedCount();
         Optional<OneBlockMilestone> nextMilestone = OneBlockMilestone.nextAfter(generatedCount);
         if (nextMilestone.isEmpty()) {
            source.sendFailure(Component.literal("There is no later milestone reward."));
            return 0;
         } else {
            long targetCount = Math.max(0L, nextMilestone.get().threshold() - 1L);
            data.setGeneratedCount(targetCount);
            source.sendSuccess(
               () -> Component.literal("Set count to " + targetCount + ". Break the OneBlock to receive " + nextMilestone.get().displayName() + "."), true
            );
            return 1;
         }
      }
   }

   private static int debugForceChest(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         OneBlockSavedData data = OneBlockSavedData.get(source.getLevel());
         if (!OneBlockCore.forceChest(source.getLevel(), data)) {
            source.sendFailure(Component.literal("Set a OneBlock position before forcing a chest."));
            return 0;
         } else {
            source.sendSuccess(() -> Component.literal("Forced the active OneBlock to a phase loot chest."), true);
            return 1;
         }
      }
   }

   private static int debugStarterCraftingTest(CommandSourceStack source, int draws) {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      ServerLevel level = source.getLevel();
      OneBlockSavedData data = OneBlockSavedData.get(level);
      Optional<BlockPos> pos = data.getOneBlockPos();
      if (pos.isEmpty()) {
         source.sendFailure(Component.literal("Set a OneBlock position before running this test."));
         return 0;
      }

      int craftingTablesThisRun = 0;

      for (int i = 0; i < draws; i++) {
         BlockState state = OneBlockCore.getSafeRandomState(level, pos.get(), level.getRandom(), OneBlockPhase.STARTER);
         if (state.is(Blocks.CRAFTING_TABLE)) {
            craftingTablesThisRun++;
         }
      }

      int totalGranted = data.getCraftingTablesGranted();
      int craftingTablesThisRunFinal = craftingTablesThisRun;
      source.sendSuccess(
         () -> Component.literal(
            "Drew "
               + draws
               + " Starter blocks: "
               + craftingTablesThisRunFinal
               + " were Crafting Table this run. Lifetime granted so far: "
               + totalGranted
               + "/2."
         ),
         true
      );
      return 1;
   }

   private static int debugRemnantStatus(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      OneBlockSavedData data = OneBlockSavedData.get(source.getLevel());
      source.sendSuccess(() -> Component.literal("Soul Remnant Debug").withStyle(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.BOLD}), false);
      source.sendSuccess(
         () -> statLine("Active remnants: ", Component.literal(Integer.toString(data.getActiveVoidRemnantCount())).withStyle(ChatFormatting.YELLOW)), false
      );
      if (source.getEntity() instanceof ServerPlayer player) {
         Optional<OneBlockSavedData.VoidRemnant> remnant = OneBlockRemnants.getPlayerRemnant(player);
         source.sendSuccess(
            () -> statLine(
               "Your remnant: ",
               (Component)remnant.<MutableComponent>map(
                     value -> Component.literal(value.itemCount() + " items at " + value.pos().getX() + ", " + value.pos().getY() + ", " + value.pos().getZ())
                        .withStyle(ChatFormatting.YELLOW)
                  )
                  .orElseGet(() -> Component.literal("none").withStyle(ChatFormatting.GRAY))
            ),
            false
         );
      }

      return 1;
   }

   private static int debugRemnantCreate(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      ServerPlayer player = source.getPlayerOrException();
      if (!OneBlockRemnants.forceCreate(player)) {
         source.sendFailure(Component.literal("No valid distant Soul Remnant position was found."));
         return 0;
      }
      source.sendSuccess(() -> Component.literal("Created a test Soul Remnant 45-75 blocks from the OneBlock."), true);
      return 1;
   }

   private static int debugRemnantClear(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      ServerPlayer player = source.getPlayerOrException();
      int removed = OneBlockRemnants.clearForPlayer(player);
      source.sendSuccess(() -> Component.literal("Cleared " + removed + " Soul Remnant(s)."), true);
      return 1;
   }

   private static int debugTriggerTrader(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         ServerPlayer player = source.getPlayerOrException();
         ServerLevel level = source.getLevel();
         Optional<BlockPos> centerPos = OneBlockSavedData.get(level).getOneBlockPos();
         if (centerPos.isEmpty()) {
            source.sendFailure(Component.literal("Set a OneBlock position before forcing a trader."));
            return 0;
         } else {
            OneBlockPhase phase = OneBlockPhase.forCount(OneBlockSavedData.get(level).getGeneratedCount());
            if (!OneBlockCore.debugForceTrader(level, centerPos.get(), phase, player)) {
               source.sendFailure(Component.literal("Could not find a safe position to spawn the trader."));
               return 0;
            } else {
               source.sendSuccess(() -> Component.literal("Forced a Wandering Trader to spawn."), true);
               return 1;
            }
         }
      }
   }

   private static int debugTriggerMeteor(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         ServerPlayer player = source.getPlayerOrException();
         ServerLevel level = source.getLevel();
         Optional<BlockPos> centerPos = OneBlockSavedData.get(level).getOneBlockPos();
         if (centerPos.isEmpty()) {
            source.sendFailure(Component.literal("Set a OneBlock position before forcing a meteor."));
            return 0;
         } else if (!OneBlockCore.debugForceMeteor(level, centerPos.get(), player)) {
            source.sendFailure(Component.literal("Could not schedule a meteor impact (one may already be pending)."));
            return 0;
         } else {
            source.sendSuccess(() -> Component.literal("Forced a meteor impact to be scheduled."), true);
            return 1;
         }
      }
   }

   private static int debugTriggerMiniboss(CommandSourceStack source) throws CommandSyntaxException {
      if (!hasOperatorPermission(source)) {
         return 0;
      } else {
         ServerPlayer player = source.getPlayerOrException();
         ServerLevel level = source.getLevel();
         Optional<BlockPos> centerPos = OneBlockSavedData.get(level).getOneBlockPos();
         if (centerPos.isEmpty()) {
            source.sendFailure(Component.literal("Set a OneBlock position before forcing a miniboss."));
            return 0;
         } else {
            OneBlockPhase phase = OneBlockPhase.forCount(OneBlockSavedData.get(level).getGeneratedCount());
            if (!OneBlockCore.debugForceMiniboss(level, centerPos.get(), phase, player)) {
               source.sendFailure(Component.literal("Could not find a safe position to spawn the miniboss."));
               return 0;
            } else {
               source.sendSuccess(() -> Component.literal("Forced a miniboss to spawn."), true);
               return 1;
            }
         }
      }
   }

   private static int debugEvents(CommandSourceStack source) {
      if (!hasOperatorPermission(source)) {
         return 0;
      }

      long generatedCount = OneBlockSavedData.get(source.getLevel()).getGeneratedCount();
      OneBlockCore.EventDebugInfo debugInfo = OneBlockCore.getEventDebugInfo(source.getLevel(), generatedCount);
      source.sendSuccess(
         () -> Component.literal("CraftBound OneBlock Event Debug").withStyle(new ChatFormatting[]{ChatFormatting.GOLD, ChatFormatting.BOLD}), false
      );
      source.sendSuccess(() -> statLine("Current phase: ", Component.literal(debugInfo.phase().displayName()).withStyle(ChatFormatting.GREEN)), false);
      source.sendSuccess(() -> statLine("Blocks generated: ", Component.literal(Long.toString(generatedCount)).withStyle(ChatFormatting.YELLOW)), false);
      source.sendSuccess(() -> statLine("Events allowed: ", yesNo(debugInfo.eventsAllowedNow())), false);
      source.sendSuccess(() -> statLine("Event cooldown: ", cooldownMessage(debugInfo.eventCooldownTicks())), false);
      source.sendSuccess(() -> statLine("Wave cooldown: ", cooldownMessage(debugInfo.waveCooldownTicks())), false);
      source.sendSuccess(() -> statLine("Last event: ", Component.literal(debugInfo.lastEventType()).withStyle(ChatFormatting.AQUA)), false);
      source.sendSuccess(() -> statLine("Cave ambushes unlocked: ", yesNo(debugInfo.caveAmbushesUnlocked())), false);
      return 1;
   }

   private static Component nextPhaseMessage(long generatedCount) {
      Optional<OneBlockPhase> nextPhase = OneBlockPhase.nextAfter(generatedCount);
      if (nextPhase.isPresent()) {
         long remainingBlocks = nextPhase.get().startCount() - generatedCount;
         return Component.literal("Next phase: ")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal(nextPhase.get().displayName()).withStyle(ChatFormatting.GREEN))
            .append(Component.literal(" in ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(remainingBlocks)).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" blocks").withStyle(ChatFormatting.GRAY));
      } else {
         return statLine("Next phase: ", Component.literal("none").withStyle(ChatFormatting.YELLOW));
      }
   }

   private static Component nextMilestoneMessage(long generatedCount) {
      Optional<OneBlockMilestone> nextMilestone = OneBlockMilestone.nextAfter(generatedCount);
      return nextMilestone.isPresent()
         ? Component.literal("Next reward: ")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal(nextMilestone.get().displayName()).withStyle(ChatFormatting.AQUA))
            .append(Component.literal(" at ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(nextMilestone.get().threshold())).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" blocks").withStyle(ChatFormatting.GRAY))
         : statLine("Next reward: ", Component.literal("none").withStyle(ChatFormatting.YELLOW));
   }

   private static Component nextPhaseProgressMessage(long generatedCount, Optional<OneBlockPhase> nextPhase) {
      if (nextPhase.isPresent()) {
         long remainingBlocks = nextPhase.get().startCount() - generatedCount;
         return Component.literal("Next phase: ")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal(nextPhase.get().displayName()).withStyle(ChatFormatting.GREEN))
            .append(Component.literal(" at ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(nextPhase.get().startCount())).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" blocks (").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(remainingBlocks)).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" remaining)").withStyle(ChatFormatting.GRAY));
      } else {
         return statLine("Next phase: ", Component.literal("none - final phase").withStyle(ChatFormatting.YELLOW));
      }
   }

   private static Component nextMilestoneProgressMessage(long generatedCount, Optional<OneBlockMilestone> nextMilestone) {
      if (nextMilestone.isPresent()) {
         long remainingBlocks = nextMilestone.get().threshold() - generatedCount;
         return Component.literal("Next milestone: ")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal(nextMilestone.get().displayName()).withStyle(ChatFormatting.AQUA))
            .append(Component.literal(" at ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(nextMilestone.get().threshold())).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" blocks (").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(Long.toString(remainingBlocks)).withStyle(ChatFormatting.YELLOW))
            .append(Component.literal(" remaining)").withStyle(ChatFormatting.GRAY));
      } else {
         return statLine("Next milestone: ", Component.literal("none").withStyle(ChatFormatting.YELLOW));
      }
   }

   private static String upcomingResources(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER -> "wood, dirt, food";
         case FOREST_AND_FARMING -> "saplings, crops, animals";
         case STONE_CAVES -> "coal, copper, iron";
         case DEEP_CAVES -> "deepslate, redstone, lapis, diamonds";
         case DESERT_AND_OCEAN -> "sandstone, clay, prismarine";
         case SNOW_AND_TAIGA -> "spruce, snow, ice";
         case JUNGLE_AND_SWAMP -> "jungle wood, mud, slime";
         case DUNGEON -> "combat loot, mob drops, ores";
         case NETHER -> "quartz, gold, glowstone";
         case END -> "ender pearls, chorus fruit, amethyst";
         case ENDGAME -> "diamonds, emeralds, ancient debris";
      };
   }

   private static Component possibleEventsMessage(long generatedCount) {
      String text;
      if (generatedCount < 120L) {
         text = "rare reward chests after 120 blocks; passive animals after 150";
      } else if (generatedCount < 150L) {
         text = "rare reward chests can appear; passive animals after 150";
      } else if (generatedCount < 250L) {
         text = "rare reward chests and rare chickens, cooldown-gated";
      } else {
         text = "rare reward chests and cooldown-gated passive animals";
      }

      return statLine("Possible events: ", Component.literal(text).withStyle(ChatFormatting.DARK_AQUA));
   }

   private static MutableComponent cooldownMessage(long cooldownTicks) {
      if (cooldownTicks <= 0L) {
         return Component.literal("ready").withStyle(ChatFormatting.GREEN);
      }

      long seconds = (cooldownTicks + 19L) / 20L;
      return Component.literal(seconds + "s").withStyle(ChatFormatting.YELLOW);
   }

   private static MutableComponent yesNo(boolean value) {
      return Component.literal(value ? "yes" : "no").withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
   }

   private static MutableComponent statLine(String label, Component value) {
      return Component.literal(label).withStyle(ChatFormatting.GRAY).append(value);
   }

   private static MutableComponent commandHelpLine(String command, String description) {
      return Component.literal(command).withStyle(ChatFormatting.AQUA).append(Component.literal(" - " + description).withStyle(ChatFormatting.GRAY));
   }
}
