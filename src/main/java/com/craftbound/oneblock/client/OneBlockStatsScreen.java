package com.craftbound.oneblock.client;

import com.craftbound.oneblock.OneBlockAchievement;
import com.craftbound.oneblock.OneBlockAura;
import com.craftbound.oneblock.OneBlockClientConfig;
import com.craftbound.oneblock.OneBlockLogEntry;
import com.craftbound.oneblock.OneBlockMilestone;
import com.craftbound.oneblock.OneBlockNetworking;
import com.craftbound.oneblock.OneBlockPerk;
import com.craftbound.oneblock.OneBlockPerks;
import com.craftbound.oneblock.OneBlockPhase;
import com.craftbound.oneblock.OneBlockStatsMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.network.PacketDistributor;

public final class OneBlockStatsScreen extends AbstractContainerScreen<OneBlockStatsMenu> {
   private static final ResourceLocation PANEL_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("popup/background");
   private static final ResourceLocation TASK_FRAME_OBTAINED_SPRITE = ResourceLocation.withDefaultNamespace("advancements/task_frame_obtained");
   private static final ResourceLocation TASK_FRAME_UNOBTAINED_SPRITE = ResourceLocation.withDefaultNamespace("advancements/task_frame_unobtained");
   private static final ResourceLocation GOAL_FRAME_OBTAINED_SPRITE = ResourceLocation.withDefaultNamespace("advancements/goal_frame_obtained");
   private static final int TITLE_COLOR = -10496;
   private static final int TEXT_COLOR = -2041656;
   private static final int DIM_TEXT_COLOR = -6517644;
   private static final int DIVIDER_COLOR = -10859459;
   private static final int PHASE_NAME_COLOR = -2848;
   private static final int ACCENT_VALUE_COLOR = -11141121;
   private static final int WARM_OVERLAY_INSET = 7;
   private static final int HEADER_ZONE_COLOR = -11914728;
   private static final int TAB_ROW_ZONE_COLOR = -12965856;
   private static final int BODY_ZONE_COLOR = -13229549;
   private static final int FOOTER_ZONE_COLOR = -14016744;
   private static final int FOOTER_ZONE_HEIGHT = 28;
   private static final int PANEL_BORDER_THICKNESS = 4;
   private static final int PHASE_BADGE_HEIGHT = 14;
   private static final int PHASE_BADGE_PADDING_X = 5;
   private static final int PHASE_BADGE_MARGIN_RIGHT = 16;
   private static final int PHASE_BADGE_MARGIN_TOP = 13;
   private static final int BADGE_TEXT_COLOR = -15068145;
   private static final int TAB_ACTIVE_COLOR = -10859982;
   private static final int TAB_INACTIVE_COLOR = -13752800;
   private static final int TAB_HORIZONTAL_PADDING = 9;
   private static final int TAB_GAP = 5;
   private static final int TAB_ICON_SIZE = 16;
   private static final int TAB_ICON_TEXT_GAP = 4;
   private static final int FRAME_SIZE = 30;
   private static final int FRAME_SPACING = 2;
   private static final int FRAME_ICON_INSET = 7;
   private static final int PROGRESS_BAR_HEIGHT = 7;
   private static final int PROGRESS_BAR_TRACK_COLOR = -12766683;
   private static final int PERK_NODE_SIZE = 30;
   private static final int PERK_COL_GAP = 22;
   private static final int PERK_ROW_GAP = 26;
   private static final int PERK_TREE_COLUMNS = 4;
   private static final int PERK_TREE_ROWS = 3;
   private static final int PERK_LINE_THICKNESS = 2;
   private static final int PERK_LINE_COLOR = -9741758;
   private static final int PERK_LOCKED_OVERLAY_COLOR = -1728053248;
   private static final int PERK_TIER_BADGE_GAP = 2;
   private static final int TITLE_Y = 14;
   private static final int TAB_ROW_Y = 30;
   private static final int TAB_ROW_HEIGHT = 21;
   private static final int DIVIDER_AFTER_TABS_Y = 56;
   private static final int CONTENT_START_Y = 65;
   private static final int TRACK_Y = 65;
   private static final int PROGRESS_BAR_Y = 102;
   private static final int DIVIDER_AFTER_PROGRESS_Y = 118;
   private static final int PROGRESS_STATS_START_Y = 127;
   private static final int LINE_HEIGHT = 14;
   private static final int MILESTONE_LINE_HEIGHT = 21;
   private static final int MILESTONE_ICON_SIZE = 16;
   private static final int PROGRESS_CONTENT_HEIGHT = 148;
   private static final int ACHIEVEMENT_SUMMARY_GAP = 9;
   private static final int STATS_LINE_COUNT = 4;
   private static final int STATS_CONTENT_HEIGHT = 56;
   private static final int SETTINGS_ROW_HEIGHT = 19;
   private static final int SETTINGS_ROW_GAP = 7;
   private static final int SETTINGS_TOGGLE_WIDTH = 52;
   private static final int SETTINGS_TOGGLES_HEIGHT = OneBlockStatsScreen.SettingToggle.values().length * 26 - 7;
   private static final int AURA_SECTION_GAP = 12;
   private static final int AURA_ROW_HEIGHT = 19;
   private static final int AURA_ROW_GAP = 7;
   private static final int AURA_STATE_WIDTH = 70;
   private static final int AURA_SECTION_HEIGHT = 14 + OneBlockAura.values().length * 26 - 7;
   private static final int SETTINGS_CONTENT_HEIGHT = SETTINGS_TOGGLES_HEIGHT + 12 + AURA_SECTION_HEIGHT;
   private static final int EVENT_LOG_VISIBLE_LINES = 10;
   private static final int EVENT_LOG_CONTENT_HEIGHT = 140;
   private static final int BOTTOM_PADDING = 14;
   private OneBlockStatsScreen.Tab activeTab = OneBlockStatsScreen.Tab.PROGRESS;
   private static final OneBlockStatsScreen.PerkNode[] PERK_LAYOUT = new OneBlockStatsScreen.PerkNode[]{
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.SWIFT_STRIDES, 0.0F, 0),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.FEATHERFALL, 0.0F, 1),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.IRON_LUNGS, 0.0F, 2),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.THICK_SKIN, 1.5F, 0),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.COMBAT_TRAINING, 1.0F, 1),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.WELL_FED, 2.0F, 1),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.EFFICIENT_MINER, 3.0F, 0),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.EXTENDED_REACH, 3.0F, 1),
      new OneBlockStatsScreen.PerkNode(OneBlockPerk.LUCKY_PROSPECTOR, 3.0F, 2)
   };

   public OneBlockStatsScreen(OneBlockStatsMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      Font font = Minecraft.getInstance().font;
      int trackWidth = trackWidth();
      this.imageWidth = Math.max(Math.max(trackWidth + 32, 260), tabRowWidth(font));
      this.imageHeight = 65 + this.tallestContentHeight() + 14;
      this.titleLabelX = 9;
      this.titleLabelY = 14;
   }

   private int tallestContentHeight() {
      int progressOrAchievements = Math.max(148, this.achievementsContentHeight());
      progressOrAchievements = Math.max(progressOrAchievements, this.perksContentHeight());
      int statsOrSettings = Math.max(56, SETTINGS_CONTENT_HEIGHT);
      return Math.max(Math.max(progressOrAchievements, statsOrSettings), 140);
   }

   private int achievementsContentHeight() {
      int rows = this.achievementRows();
      return rows * 30 + (rows - 1) * 2 + 9 + 14;
   }

   private int achievementColumns() {
      return Math.max(1, (this.imageWidth - 16 + 2) / 32);
   }

   private int achievementRows() {
      int columns = this.achievementColumns();
      int achievementCount = OneBlockAchievement.values().length;
      return (achievementCount + columns - 1) / columns;
   }

   private static OneBlockStatsScreen.PerkNode perkNode(OneBlockPerk perk) {
      for (OneBlockStatsScreen.PerkNode node : PERK_LAYOUT) {
         if (node.perk() == perk) {
            return node;
         }
      }

      throw new IllegalStateException("No tree position defined for perk " + perk);
   }

   private static int perkGridWidth() {
      return 186;
   }

   private static int perkGridHeight() {
      return 142;
   }

   private int perkGridStartX() {
      return this.leftPos + (this.imageWidth - perkGridWidth()) / 2;
   }

   private int perkGridStartY() {
      return this.topPos + 65;
   }

   private int perkNodeX(OneBlockPerk perk) {
      return this.perkGridStartX() + Math.round(perkNode(perk).column() * 52.0F);
   }

   private int perkNodeY(OneBlockPerk perk) {
      return this.perkGridStartY() + perkNode(perk).row() * 56;
   }

   private int perksContentHeight() {
      return perkGridHeight() + 9 + 28;
   }

   private static int trackWidth() {
      int phaseCount = OneBlockPhase.values().length;
      return phaseCount * 30 + (phaseCount - 1) * 2;
   }

   private int trackStartX() {
      return this.leftPos + (this.imageWidth - trackWidth()) / 2;
   }

   private int trackY() {
      return this.topPos + 65;
   }

   private int frameX(int index) {
      return this.trackStartX() + index * 32;
   }

   private static int tabButtonWidth(Font font, OneBlockStatsScreen.Tab tab) {
      return 38 + font.width(tab.label());
   }

   private static Item tabIcon(OneBlockStatsScreen.Tab tab) {
      return switch (tab) {
         case PROGRESS -> Items.COMPASS;
         case ACHIEVEMENTS -> Items.NETHER_STAR;
         case PERKS -> Items.EXPERIENCE_BOTTLE;
         case STATS -> Items.CLOCK;
         case EVENT_LOG -> Items.BOOK;
         case SETTINGS -> Items.REDSTONE_TORCH;
      };
   }

   private static int tabAccentColor(OneBlockStatsScreen.Tab tab) {
      return switch (tab) {
         case PROGRESS -> -10496;
         case ACHIEVEMENTS -> -5011201;
         case PERKS -> -8593248;
         case STATS -> -11141121;
         case EVENT_LOG -> -3431588;
         case SETTINGS -> -6305317;
      };
   }

   private int tabButtonX(Font font, int index) {
      OneBlockStatsScreen.Tab[] tabs = OneBlockStatsScreen.Tab.values();
      int x = this.leftPos + 8;

      for (int i = 0; i < index; i++) {
         x += tabButtonWidth(font, tabs[i]) + 5;
      }

      return x;
   }

   private static int tabRowWidth(Font font) {
      OneBlockStatsScreen.Tab[] tabs = OneBlockStatsScreen.Tab.values();
      int total = 16;

      for (OneBlockStatsScreen.Tab tab : tabs) {
         total += tabButtonWidth(font, tab);
      }

      return total + 5 * (tabs.length - 1);
   }

   private static Item phaseIcon(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER -> Blocks.OAK_LOG.asItem();
         case FOREST_AND_FARMING -> Blocks.BEE_NEST.asItem();
         case STONE_CAVES -> Blocks.COAL_ORE.asItem();
         case DEEP_CAVES -> Blocks.DEEPSLATE_DIAMOND_ORE.asItem();
         case DESERT_AND_OCEAN -> Blocks.SANDSTONE.asItem();
         case SNOW_AND_TAIGA -> Blocks.SPRUCE_LOG.asItem();
         case JUNGLE_AND_SWAMP -> Blocks.JUNGLE_LOG.asItem();
         case DUNGEON -> Blocks.COBWEB.asItem();
         case NETHER -> Blocks.GLOWSTONE.asItem();
         case END -> Blocks.PURPUR_BLOCK.asItem();
         case ENDGAME -> Blocks.ANCIENT_DEBRIS.asItem();
      };
   }

   private static Item achievementIcon(OneBlockAchievement achievement) {
      return switch (achievement) {
         case REACH_STARTER -> phaseIcon(OneBlockPhase.STARTER);
         case REACH_FOREST_AND_FARMING -> phaseIcon(OneBlockPhase.FOREST_AND_FARMING);
         case REACH_STONE_CAVES -> phaseIcon(OneBlockPhase.STONE_CAVES);
         case REACH_DEEP_CAVES -> phaseIcon(OneBlockPhase.DEEP_CAVES);
         case REACH_DESERT_AND_OCEAN -> phaseIcon(OneBlockPhase.DESERT_AND_OCEAN);
         case REACH_SNOW_AND_TAIGA -> phaseIcon(OneBlockPhase.SNOW_AND_TAIGA);
         case REACH_JUNGLE_AND_SWAMP -> phaseIcon(OneBlockPhase.JUNGLE_AND_SWAMP);
         case REACH_DUNGEON -> phaseIcon(OneBlockPhase.DUNGEON);
         case REACH_NETHER -> phaseIcon(OneBlockPhase.NETHER);
         case REACH_END -> phaseIcon(OneBlockPhase.END);
         case REACH_ENDGAME -> phaseIcon(OneBlockPhase.ENDGAME);
         case UNTOUCHABLE -> Items.TOTEM_OF_UNDYING;
         case CHEST_COLLECTOR -> Blocks.CHEST.asItem();
         case MINIBOSS_HUNTER -> Items.NETHERITE_SWORD;
      };
   }

   private static ItemStack milestoneIcon(OneBlockMilestone milestone) {
      OneBlockPhase.LootEntry[] lootEntries = milestone.lootEntries();
      return lootEntries.length == 0 ? ItemStack.EMPTY : new ItemStack(lootEntries[0].item());
   }

   private static int phaseProgressColor(OneBlockPhase phase) {
      return switch (phase) {
         case STARTER -> -14003;
         case FOREST_AND_FARMING -> -9450675;
         case STONE_CAVES -> -7693400;
         case DEEP_CAVES -> -11672608;
         case DESERT_AND_OCEAN -> -12601949;
         case SNOW_AND_TAIGA -> -4266251;
         case JUNGLE_AND_SWAMP -> -14047672;
         case DUNGEON -> -5227974;
         case NETHER -> -34278;
         case END -> -5085441;
         case ENDGAME -> -857899;
      };
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      OneBlockPhase currentPhase = OneBlockPhase.values()[((OneBlockStatsMenu)this.menu).getPhaseOrdinal()];
      int phaseColor = phaseProgressColor(currentPhase);
      guiGraphics.blitSprite(PANEL_BACKGROUND_SPRITE, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
      this.renderPhaseBorder(guiGraphics, phaseColor);
      this.renderBackgroundZones(guiGraphics);
      this.renderTabRow(guiGraphics);
      guiGraphics.fill(this.leftPos + 8, this.topPos + 56, this.leftPos + this.imageWidth - 8, this.topPos + 56 + 1, -10859459);
      this.renderPhaseBadge(guiGraphics, currentPhase, phaseColor);
      switch (this.activeTab) {
         case PROGRESS:
            this.renderProgressBg(guiGraphics);
            break;
         case ACHIEVEMENTS:
            this.renderAchievementsBg(guiGraphics);
            break;
         case PERKS:
            this.renderPerksBg(guiGraphics);
         case STATS:
         case EVENT_LOG:
         default:
            break;
         case SETTINGS:
            this.renderSettingsBg(guiGraphics);
      }
   }

   private void renderPhaseBorder(GuiGraphics guiGraphics, int color) {
      guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 4, color);
      guiGraphics.fill(this.leftPos, this.topPos + this.imageHeight - 4, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, color);
      guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + 4, this.topPos + this.imageHeight, color);
      guiGraphics.fill(this.leftPos + this.imageWidth - 4, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight, color);
   }

   private void renderBackgroundZones(GuiGraphics guiGraphics) {
      int left = this.leftPos + 7;
      int right = this.leftPos + this.imageWidth - 7;
      int top = this.topPos + 7;
      int bottom = this.topPos + this.imageHeight - 7;
      int tabRowTop = this.topPos + 30;
      int tabRowBottom = this.topPos + 56;
      guiGraphics.fill(left, top, right, tabRowTop, -11914728);
      guiGraphics.fill(left, tabRowTop, right, tabRowBottom, -12965856);
      if (this.activeTab == OneBlockStatsScreen.Tab.PROGRESS) {
         int footerTop = bottom - 28;
         guiGraphics.fill(left, tabRowBottom, right, footerTop, -13229549);
         guiGraphics.fill(this.leftPos + 8, footerTop, this.leftPos + this.imageWidth - 8, footerTop + 1, -10859459);
         guiGraphics.fill(left, footerTop + 1, right, bottom, -14016744);
      } else {
         guiGraphics.fill(left, tabRowBottom, right, bottom, -13229549);
      }
   }

   private void renderPhaseBadge(GuiGraphics guiGraphics, OneBlockPhase phase, int color) {
      String label = phase.displayName().toUpperCase(Locale.ROOT);
      int textWidth = this.font.width(label);
      int badgeWidth = textWidth + 10;
      int badgeX = this.leftPos + this.imageWidth - 16 - badgeWidth;
      int badgeY = this.topPos + 13;
      guiGraphics.fill(badgeX, badgeY, badgeX + badgeWidth, badgeY + 14, color);
      int textX = badgeX + 5;
      int textY = badgeY + 2 + 1;
      guiGraphics.drawString(this.font, label, textX, textY, -15068145, false);
   }

   private void renderSettingsBg(GuiGraphics guiGraphics) {
      OneBlockStatsScreen.SettingToggle[] toggles = OneBlockStatsScreen.SettingToggle.values();
      int toggleX = this.leftPos + this.imageWidth - 8 - 52;

      for (int i = 0; i < toggles.length; i++) {
         int y = this.topPos + 65 + i * 26;
         boolean enabled = toggles[i].get();
         guiGraphics.fill(toggleX, y, toggleX + 52, y + 19, enabled ? -10859982 : -13752800);
      }

      OneBlockAura[] auras = OneBlockAura.values();
      int stateX = this.leftPos + this.imageWidth - 8 - 70;

      for (int i = 0; i < auras.length; i++) {
         int y = this.topPos + this.auraRowY(i);
         boolean unlocked = ((OneBlockStatsMenu)this.menu).isAuraUnlocked(auras[i]);
         boolean selected = unlocked && ((OneBlockStatsMenu)this.menu).getSelectedAuraOrdinal() == auras[i].ordinal();
         int color = selected ? -10859982 : -13752800;
         guiGraphics.fill(stateX, y, stateX + 70, y + 19, color);
      }
   }

   private int auraSectionY() {
      return 65 + SETTINGS_TOGGLES_HEIGHT + 12;
   }

   private int auraRowY(int index) {
      return this.auraSectionY() + 14 + index * 26;
   }

   private void renderTabRow(GuiGraphics guiGraphics) {
      OneBlockStatsScreen.Tab[] tabs = OneBlockStatsScreen.Tab.values();
      int y = this.topPos + 30;

      for (int i = 0; i < tabs.length; i++) {
         int x = this.tabButtonX(this.font, i);
         int width = tabButtonWidth(this.font, tabs[i]);
         boolean active = tabs[i] == this.activeTab;
         guiGraphics.fill(x, y, x + width, y + 21, active ? -10859982 : -13752800);
         if (active) {
            guiGraphics.fill(x, y + 21 - 2, x + width, y + 21, tabAccentColor(tabs[i]));
         }

         int iconX = x + 9;
         int iconY = y + 2;
         guiGraphics.renderItem(new ItemStack(tabIcon(tabs[i])), iconX, iconY);
         int textX = iconX + 16 + 4;
         int textY = y + 6;
         guiGraphics.drawString(this.font, tabs[i].label(), textX, textY, active ? -2848 : -6517644, false);
      }
   }

   private void renderProgressBg(GuiGraphics guiGraphics) {
      guiGraphics.fill(this.leftPos + 8, this.topPos + 118, this.leftPos + this.imageWidth - 8, this.topPos + 118 + 1, -10859459);
      int dividerBeforeRemnantY = 190;
      guiGraphics.fill(
         this.leftPos + 8, this.topPos + dividerBeforeRemnantY, this.leftPos + this.imageWidth - 8, this.topPos + dividerBeforeRemnantY + 1, -10859459
      );
      OneBlockPhase[] phases = OneBlockPhase.values();
      int currentOrdinal = ((OneBlockStatsMenu)this.menu).getPhaseOrdinal();
      int trackY = this.trackY();

      for (int i = 0; i < phases.length; i++) {
         int frameX = this.frameX(i);
         ResourceLocation frameSprite = i < currentOrdinal
            ? TASK_FRAME_OBTAINED_SPRITE
            : (i == currentOrdinal ? GOAL_FRAME_OBTAINED_SPRITE : TASK_FRAME_UNOBTAINED_SPRITE);
         guiGraphics.blitSprite(frameSprite, frameX, trackY, 30, 30);
         guiGraphics.renderItem(new ItemStack(phaseIcon(phases[i])), frameX + 7, trackY + 7);
      }

      this.renderPhaseProgressBar(guiGraphics, this.topPos + 102);
   }

   private void renderAchievementsBg(GuiGraphics guiGraphics) {
      OneBlockAchievement[] achievements = OneBlockAchievement.values();
      int columns = this.achievementColumns();
      int gridWidth = columns * 30 + (columns - 1) * 2;
      int startX = this.leftPos + (this.imageWidth - gridWidth) / 2;
      int startY = this.topPos + 65;

      for (int i = 0; i < achievements.length; i++) {
         int col = i % columns;
         int row = i / columns;
         int x = startX + col * 32;
         int y = startY + row * 32;
         boolean complete = ((OneBlockStatsMenu)this.menu).isAchievementComplete(achievements[i]);
         guiGraphics.blitSprite(complete ? TASK_FRAME_OBTAINED_SPRITE : TASK_FRAME_UNOBTAINED_SPRITE, x, y, 30, 30);
         guiGraphics.renderItem(new ItemStack(achievementIcon(achievements[i])), x + 7, y + 7);
         guiGraphics.fill(x, y + 30, x + 30, y + 30 + 2, achievementCategoryColor(achievements[i]));
      }
   }

   private void renderPerksBg(GuiGraphics guiGraphics) {
      OneBlockPerk[] perks = OneBlockPerk.values();

      for (OneBlockPerk perk : perks) {
         perk.prerequisite().ifPresent(prerequisite -> this.drawPerkConnector(guiGraphics, prerequisite, perk));
      }

      for (OneBlockPerk perk : perks) {
         int x = this.perkNodeX(perk);
         int y = this.perkNodeY(perk);
         int tier = ((OneBlockStatsMenu)this.menu).getPerkTier(perk);
         boolean maxed = tier >= perk.maxTier();
         boolean unlocked = ((OneBlockStatsMenu)this.menu).isPerkPrerequisiteMet(perk);
         boolean claimable = unlocked && !maxed && ((OneBlockStatsMenu)this.menu).getUnspentPerkPoints() > 0;
         ResourceLocation frameSprite = !maxed && tier <= 0
            ? (claimable ? GOAL_FRAME_OBTAINED_SPRITE : TASK_FRAME_UNOBTAINED_SPRITE)
            : TASK_FRAME_OBTAINED_SPRITE;
         guiGraphics.blitSprite(frameSprite, x, y, 30, 30);
         guiGraphics.renderItem(new ItemStack(perkIcon(perk)), x + 7, y + 7);
         if (!unlocked) {
            guiGraphics.fill(x, y, x + 30, y + 30, -1728053248);
         }

         if (tier > 0) {
            String tierText = tier + "/" + perk.maxTier();
            int textWidth = this.font.width(tierText);
            int badgeX = x + (30 - textWidth) / 2;
            int badgeY = y + 30 + 2;
            guiGraphics.drawString(this.font, tierText, badgeX, badgeY, -2041656, true);
         }
      }
   }

   private void drawPerkConnector(GuiGraphics guiGraphics, OneBlockPerk from, OneBlockPerk to) {
      int fromX = this.perkNodeX(from) + 15;
      int fromY = this.perkNodeY(from) + 30;
      int toX = this.perkNodeX(to) + 15;
      int toY = this.perkNodeY(to);
      int midY = (fromY + toY) / 2;
      int half = 1;
      guiGraphics.fill(fromX - half, fromY, fromX + half + 1, midY, -9741758);
      guiGraphics.fill(Math.min(fromX, toX), midY - half, Math.max(fromX, toX) + 1, midY + half + 1, -9741758);
      guiGraphics.fill(toX - half, midY, toX + half + 1, toY, -9741758);
   }

   private static Item perkIcon(OneBlockPerk perk) {
      return switch (perk) {
         case SWIFT_STRIDES -> Items.FEATHER;
         case EFFICIENT_MINER -> Items.IRON_PICKAXE;
         case THICK_SKIN -> Items.IRON_CHESTPLATE;
         case FEATHERFALL -> Blocks.SLIME_BLOCK.asItem();
         case LUCKY_PROSPECTOR -> Items.EMERALD;
         case COMBAT_TRAINING -> Items.IRON_SWORD;
         case EXTENDED_REACH -> Items.FISHING_ROD;
         case IRON_LUNGS -> Items.TURTLE_HELMET;
         case WELL_FED -> Items.COOKED_BEEF;
      };
   }

   private static int achievementCategoryColor(OneBlockAchievement achievement) {
      Optional<OneBlockPhase> phase = achievement.phase();
      if (phase.isPresent()) {
         return phaseProgressColor(phase.get());
      }

      return switch (achievement) {
         case UNTOUCHABLE -> -6305317;
         case CHEST_COLLECTOR -> -2518485;
         case MINIBOSS_HUNTER -> -3584177;
         default -> -6517644;
      };
   }

   private void renderPhaseProgressBar(GuiGraphics guiGraphics, int y) {
      long generatedCount = ((OneBlockStatsMenu)this.menu).getGeneratedCount();
      OneBlockPhase currentPhase = OneBlockPhase.values()[((OneBlockStatsMenu)this.menu).getPhaseOrdinal()];
      Optional<OneBlockPhase> nextPhase = OneBlockPhase.nextAfter(generatedCount);
      int barX = this.leftPos + 12;
      int barWidth = this.imageWidth - 24;
      guiGraphics.fill(barX, y, barX + barWidth, y + 7, -12766683);
      float ratio;
      if (nextPhase.isPresent()) {
         long span = nextPhase.get().startCount() - currentPhase.startCount();
         long progressed = generatedCount - currentPhase.startCount();
         ratio = span > 0L ? (float)progressed / (float)span : 1.0F;
      } else {
         ratio = 1.0F;
      }

      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int filledWidth = Math.round(barWidth * ratio);
      if (filledWidth > 0) {
         guiGraphics.fill(barX, y, barX + filledWidth, y + 7, phaseProgressColor(currentPhase));
      }
   }

   private int drawSegment(GuiGraphics guiGraphics, String text, int x, int y, int color) {
      guiGraphics.drawString(this.font, text, x, y, color, false);
      return x + this.font.width(text);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, -10496, false);
      switch (this.activeTab) {
         case PROGRESS:
            this.renderProgressLabels(guiGraphics);
            break;
         case ACHIEVEMENTS:
            this.renderAchievementsLabels(guiGraphics);
            break;
         case PERKS:
            this.renderPerksLabels(guiGraphics);
            break;
         case STATS:
            this.renderStatsLabels(guiGraphics);
            break;
         case EVENT_LOG:
            this.renderEventLogLabels(guiGraphics);
            break;
         case SETTINGS:
            this.renderSettingsLabels(guiGraphics);
      }
   }

   private void renderEventLogLabels(GuiGraphics guiGraphics) {
      List<OneBlockNetworking.EventLogSyncPayload.LogEntryData> entries = OneBlockClientEventLog.getEntries();
      if (entries.isEmpty()) {
         guiGraphics.drawString(this.font, "No events logged yet.", 8, 65, -6517644, false);
      } else {
         int lineCount = Math.min(10, entries.size());
         int y = 65;

         for (int i = 0; i < lineCount; i++) {
            OneBlockNetworking.EventLogSyncPayload.LogEntryData entry = entries.get(entries.size() - 1 - i);
            int x = this.drawSegment(guiGraphics, "[" + entry.type() + "] ", 8, y, logTypeColor(entry.type()));
            this.drawSegment(guiGraphics, entry.message() + " (#" + entry.generatedCount() + ")", x, y, -2041656);
            y += 14;
         }
      }
   }

   private static int logTypeColor(String typeName) {
      try {
         return switch (OneBlockLogEntry.LogType.valueOf(typeName)) {
            case PHASE -> -10496;
            case MILESTONE -> -11751600;
            case CHEST -> -26624;
            case ACHIEVEMENT -> -5011201;
            case WAVE -> -1739917;
            case ANIMAL -> -8331096;
            case TRADER -> -11740749;
            case METEOR -> -2070785;
            case MINIBOSS -> -6742226;
            case PERK -> -8593248;
            case REMNANT -> -11149088;
         };
      } catch (IllegalArgumentException unknownType) {
         return -2041656;
      }
   }

   private void renderSettingsLabels(GuiGraphics guiGraphics) {
      OneBlockStatsScreen.SettingToggle[] toggles = OneBlockStatsScreen.SettingToggle.values();
      int toggleX = this.imageWidth - 8 - 52;

      for (int i = 0; i < toggles.length; i++) {
         int y = 65 + i * 26;
         guiGraphics.drawString(this.font, toggles[i].label(), 8, y + 5, -2041656, false);
         boolean enabled = toggles[i].get();
         String stateText = enabled ? "ON" : "OFF";
         int textWidth = this.font.width(stateText);
         int textX = toggleX + (52 - textWidth) / 2;
         guiGraphics.drawString(this.font, stateText, textX, y + 5, enabled ? -2848 : -6517644, false);
      }

      guiGraphics.drawString(this.font, "Block aura", 8, this.auraSectionY(), -6517644, false);
      OneBlockAura[] auras = OneBlockAura.values();
      int stateX = this.imageWidth - 8 - 70;

      for (int i = 0; i < auras.length; i++) {
         int y = this.auraRowY(i);
         boolean unlocked = ((OneBlockStatsMenu)this.menu).isAuraUnlocked(auras[i]);
         boolean selected = unlocked && ((OneBlockStatsMenu)this.menu).getSelectedAuraOrdinal() == auras[i].ordinal();
         int nameColor = !unlocked ? -6517644 : (selected ? -2848 : -2041656);
         guiGraphics.drawString(this.font, auras[i].displayName(), 8, y + 5, nameColor, false);
         String stateLabel = selected ? "SELECTED" : (unlocked ? "SELECT" : "LOCKED");
         int stateTextWidth = this.font.width(stateLabel);
         int stateTextX = stateX + (70 - stateTextWidth) / 2;
         guiGraphics.drawString(this.font, stateLabel, stateTextX, y + 5, selected ? -2848 : -6517644, false);
      }
   }

   private void renderProgressLabels(GuiGraphics guiGraphics) {
      long generatedCount = ((OneBlockStatsMenu)this.menu).getGeneratedCount();
      OneBlockPhase currentPhase = OneBlockPhase.values()[((OneBlockStatsMenu)this.menu).getPhaseOrdinal()];
      Optional<OneBlockPhase> nextPhase = OneBlockPhase.nextAfter(generatedCount);
      int y = 127;
      int x = this.drawSegment(guiGraphics, "Phase: ", 8, y, -2041656);
      this.drawSegment(guiGraphics, currentPhase.displayName(), x, y, -2848);
      y += 14;
      x = this.drawSegment(guiGraphics, "Blocks generated: ", 8, y, -2041656);
      this.drawSegment(guiGraphics, String.valueOf(generatedCount), x, y, -11141121);
      y += 14;
      if (nextPhase.isPresent()) {
         long remaining = nextPhase.get().startCount() - generatedCount;
         x = this.drawSegment(guiGraphics, "Next phase (" + nextPhase.get().displayName() + "): ", 8, y, -2041656);
         x = this.drawSegment(guiGraphics, String.valueOf(remaining), x, y, -11141121);
         this.drawSegment(guiGraphics, " blocks", x, y, -2041656);
      } else {
         guiGraphics.drawString(this.font, "Final phase reached", 8, y, -2041656, false);
      }

      y += 14;
      long nextMilestoneThreshold = ((OneBlockStatsMenu)this.menu).getNextMilestoneThreshold();
      if (nextMilestoneThreshold >= 0L) {
         Optional<OneBlockMilestone> nextMilestone = OneBlockMilestone.at(nextMilestoneThreshold);
         long remaining = nextMilestoneThreshold - generatedCount;
         String milestoneName = nextMilestone.map(OneBlockMilestone::displayName).orElse("Unknown Reward");
         int textX = 8;
         if (nextMilestone.isPresent()) {
            guiGraphics.renderItem(milestoneIcon(nextMilestone.get()), 8, y);
            textX = 28;
         }

         int textY = y + 3;
         textX = this.drawSegment(guiGraphics, "Next milestone (" + milestoneName + "): ", textX, textY, -2041656);
         textX = this.drawSegment(guiGraphics, String.valueOf(remaining), textX, textY, -11141121);
         this.drawSegment(guiGraphics, " blocks", textX, textY, -2041656);
      } else {
         guiGraphics.drawString(this.font, "All milestones claimed", 8, y + 3, -6517644, false);
      }

      y += 29;
      String remnantStatus = ((OneBlockStatsMenu)this.menu).isRemnantActive() ? "Soul Remnant: active, awaiting recovery" : "Soul Remnant: none";
      guiGraphics.drawString(this.font, remnantStatus, 8, y, ((OneBlockStatsMenu)this.menu).isRemnantActive() ? -10496 : -6517644, false);
   }

   private void renderAchievementsLabels(GuiGraphics guiGraphics) {
      int rows = this.achievementRows();
      int gridHeight = rows * 30 + (rows - 1) * 2;
      int y = 65 + gridHeight + 9;
      int completed = 0;

      for (OneBlockAchievement achievement : OneBlockAchievement.values()) {
         if (((OneBlockStatsMenu)this.menu).isAchievementComplete(achievement)) {
            completed++;
         }
      }

      String summary = completed + " / " + OneBlockAchievement.values().length + " achievements unlocked";
      guiGraphics.drawString(this.font, summary, 8, y, -2041656, false);
   }

   private void renderPerksLabels(GuiGraphics guiGraphics) {
      int y = 65 + perkGridHeight() + 9;
      int claimedTiers = 0;
      int totalTiers = 0;

      for (OneBlockPerk perk : OneBlockPerk.values()) {
         claimedTiers += ((OneBlockStatsMenu)this.menu).getPerkTier(perk);
         totalTiers += perk.maxTier();
      }

      int unspent = ((OneBlockStatsMenu)this.menu).getUnspentPerkPoints();
      String summary = claimedTiers + " / " + totalTiers + " perk tiers claimed - " + unspent + (unspent == 1 ? " point" : " points") + " to spend";
      guiGraphics.drawString(this.font, summary, 8, y, -2041656, false);
      y += 14;
      guiGraphics.drawString(this.font, milestoneExplanation(), 8, y, -6517644, false);
   }

   private static String milestoneExplanation() {
      Set<OneBlockMilestone> milestones = OneBlockPerks.perkPointMilestones();
      long minThreshold = Long.MAX_VALUE;
      long maxThreshold = Long.MIN_VALUE;

      for (OneBlockMilestone milestone : milestones) {
         minThreshold = Math.min(minThreshold, milestone.threshold());
         maxThreshold = Math.max(maxThreshold, milestone.threshold());
      }

      return "Points come from " + milestones.size() + " milestones, from " + minThreshold + " to " + maxThreshold + " blocks generated.";
   }

   private void renderStatsLabels(GuiGraphics guiGraphics) {
      int y = 65;
      int x = this.drawSegment(guiGraphics, "Total playtime: ", 8, y, -2041656);
      this.drawSegment(guiGraphics, formatPlayTicks(((OneBlockStatsMenu)this.menu).getTotalPlayTicks()), x, y, -11141121);
      y += 14;
      x = this.drawSegment(guiGraphics, "Lifetime blocks generated: ", 8, y, -2041656);
      this.drawSegment(guiGraphics, String.valueOf(((OneBlockStatsMenu)this.menu).getLifetimeGeneratedCount()), x, y, -11141121);
      y += 14;
      x = this.drawSegment(guiGraphics, "Deaths: ", 8, y, -2041656);
      this.drawSegment(guiGraphics, String.valueOf(((OneBlockStatsMenu)this.menu).getDeathCount()), x, y, -11141121);
      y += 14;
      x = this.drawSegment(guiGraphics, "Longest streak without dying: ", 8, y, -2041656);
      x = this.drawSegment(guiGraphics, String.valueOf(((OneBlockStatsMenu)this.menu).getLongestNoDeathStreak()), x, y, -11141121);
      this.drawSegment(guiGraphics, " blocks", x, y, -2041656);
   }

   private static String formatPlayTicks(long ticks) {
      long totalSeconds = ticks / 20L;
      long hours = totalSeconds / 3600L;
      long minutes = totalSeconds % 3600L / 60L;
      long seconds = totalSeconds % 60L;
      return String.format("%02d:%02d:%02d", hours, minutes, seconds);
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (button == 0) {
         int tabIndex = this.tabIndexAt(mouseX, mouseY);
         if (tabIndex >= 0) {
            this.activeTab = OneBlockStatsScreen.Tab.values()[tabIndex];
            return true;
         }

         if (this.activeTab == OneBlockStatsScreen.Tab.SETTINGS) {
            int settingIndex = this.settingToggleIndexAt(mouseX, mouseY);
            if (settingIndex >= 0) {
               OneBlockStatsScreen.SettingToggle.values()[settingIndex].toggle();
               OneBlockClientEvents.sendCurrentPreferences();
               return true;
            }

            int auraIndex = this.auraIndexAt(mouseX, mouseY);
            if (auraIndex >= 0) {
               OneBlockAura aura = OneBlockAura.values()[auraIndex];
               if (((OneBlockStatsMenu)this.menu).isAuraUnlocked(aura) && ((OneBlockStatsMenu)this.menu).getSelectedAuraOrdinal() != aura.ordinal()) {
                  PacketDistributor.sendToServer(new OneBlockNetworking.SelectAuraPayload(aura.name()), new CustomPacketPayload[0]);
               }

               return true;
            }
         }

         if (this.activeTab == OneBlockStatsScreen.Tab.PERKS) {
            Optional<OneBlockPerk> hovered = this.perkAt(mouseX, mouseY);
            if (hovered.isPresent()) {
               OneBlockPerk perk = hovered.get();
               if (((OneBlockStatsMenu)this.menu).isPerkPrerequisiteMet(perk)
                  && !((OneBlockStatsMenu)this.menu).isPerkMaxed(perk)
                  && ((OneBlockStatsMenu)this.menu).getUnspentPerkPoints() > 0) {
                  PacketDistributor.sendToServer(new OneBlockNetworking.ClaimPerkPayload(perk.name()), new CustomPacketPayload[0]);
               }

               return true;
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, button);
   }

   private Optional<OneBlockPerk> perkAt(double mouseX, double mouseY) {
      for (OneBlockPerk perk : OneBlockPerk.values()) {
         int x = this.perkNodeX(perk);
         int y = this.perkNodeY(perk);
         if (mouseX >= x && mouseX < x + 30 && mouseY >= y && mouseY < y + 30) {
            return Optional.of(perk);
         }
      }

      return Optional.empty();
   }

   private int auraIndexAt(double mouseX, double mouseY) {
      OneBlockAura[] auras = OneBlockAura.values();

      for (int i = 0; i < auras.length; i++) {
         int y = this.topPos + this.auraRowY(i);
         if (mouseX >= this.leftPos + 8 && mouseX < this.leftPos + this.imageWidth - 8 && mouseY >= y && mouseY < y + 19) {
            return i;
         }
      }

      return -1;
   }

   private int settingToggleIndexAt(double mouseX, double mouseY) {
      OneBlockStatsScreen.SettingToggle[] toggles = OneBlockStatsScreen.SettingToggle.values();
      int toggleX = this.leftPos + this.imageWidth - 8 - 52;

      for (int i = 0; i < toggles.length; i++) {
         int y = this.topPos + 65 + i * 26;
         if (mouseX >= toggleX && mouseX < toggleX + 52 && mouseY >= y && mouseY < y + 19) {
            return i;
         }
      }

      return -1;
   }

   private int tabIndexAt(double mouseX, double mouseY) {
      int y = this.topPos + 30;
      if (!(mouseY < y) && !(mouseY >= y + 21)) {
         OneBlockStatsScreen.Tab[] tabs = OneBlockStatsScreen.Tab.values();

         for (int i = 0; i < tabs.length; i++) {
            int x = this.tabButtonX(this.font, i);
            int width = tabButtonWidth(this.font, tabs[i]);
            if (mouseX >= x && mouseX < x + width) {
               return i;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      if (this.activeTab == OneBlockStatsScreen.Tab.PROGRESS) {
         this.renderPhaseTooltip(guiGraphics, mouseX, mouseY);
      } else if (this.activeTab == OneBlockStatsScreen.Tab.ACHIEVEMENTS) {
         this.renderAchievementTooltip(guiGraphics, mouseX, mouseY);
      } else if (this.activeTab == OneBlockStatsScreen.Tab.PERKS) {
         this.renderPerkTooltip(guiGraphics, mouseX, mouseY);
      } else if (this.activeTab == OneBlockStatsScreen.Tab.SETTINGS) {
         this.renderAuraTooltip(guiGraphics, mouseX, mouseY);
      }
   }

   private void renderPhaseTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      OneBlockPhase[] phases = OneBlockPhase.values();
      int trackY = this.trackY();

      for (int i = 0; i < phases.length; i++) {
         int frameX = this.frameX(i);
         if (mouseX >= frameX && mouseX < frameX + 30 && mouseY >= trackY && mouseY < trackY + 30) {
            guiGraphics.renderTooltip(this.font, Component.literal(phases[i].displayName()), mouseX, mouseY);
            break;
         }
      }
   }

   private void renderAchievementTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      OneBlockAchievement[] achievements = OneBlockAchievement.values();
      int columns = this.achievementColumns();
      int gridWidth = columns * 30 + (columns - 1) * 2;
      int startX = this.leftPos + (this.imageWidth - gridWidth) / 2;
      int startY = this.topPos + 65;

      for (int i = 0; i < achievements.length; i++) {
         int col = i % columns;
         int row = i / columns;
         int x = startX + col * 32;
         int y = startY + row * 32;
         if (mouseX >= x && mouseX < x + 30 && mouseY >= y && mouseY < y + 30) {
            OneBlockAchievement achievement = achievements[i];
            boolean complete = ((OneBlockStatsMenu)this.menu).isAchievementComplete(achievement);
            String status = complete ? "Completed" : "Locked";
            guiGraphics.renderComponentTooltip(
               this.font,
               List.of(Component.literal(achievement.displayName()), Component.literal(achievement.description()), Component.literal(status)),
               mouseX,
               mouseY
            );
            break;
         }
      }
   }

   private void renderPerkTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      Optional<OneBlockPerk> hovered = this.perkAt(mouseX, mouseY);
      if (!hovered.isEmpty()) {
         OneBlockPerk perk = hovered.get();
         int tier = ((OneBlockStatsMenu)this.menu).getPerkTier(perk);
         boolean maxed = tier >= perk.maxTier();
         boolean unlocked = ((OneBlockStatsMenu)this.menu).isPerkPrerequisiteMet(perk);
         String status;
         if (!unlocked) {
            OneBlockPerk prerequisite = perk.prerequisite().orElseThrow();
            status = "Locked - requires " + prerequisite.displayName() + " tier " + perk.prerequisiteTier();
         } else if (maxed) {
            status = "Maxed";
         } else if (((OneBlockStatsMenu)this.menu).getUnspentPerkPoints() > 0) {
            status = "Click to advance to tier " + (tier + 1);
         } else {
            status = "Available - earn a perk point first";
         }

         List<Component> lines = new ArrayList<>();
         lines.add(Component.literal(perk.displayName() + " (" + tier + "/" + perk.maxTier() + ")"));
         if (tier > 0) {
            lines.add(Component.literal("Now: " + perk.tierDescription(tier)));
         }

         if (!maxed) {
            lines.add(Component.literal("Next: " + perk.tierDescription(tier + 1)));
         }

         lines.add(Component.literal(status));
         guiGraphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
      }
   }

   private void renderAuraTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      int auraIndex = this.auraIndexAt(mouseX, mouseY);
      if (auraIndex >= 0) {
         OneBlockAura aura = OneBlockAura.values()[auraIndex];
         boolean unlocked = ((OneBlockStatsMenu)this.menu).isAuraUnlocked(aura);
         boolean selected = unlocked && ((OneBlockStatsMenu)this.menu).getSelectedAuraOrdinal() == aura.ordinal();
         String status = selected ? "Currently selected" : (unlocked ? "Click to select" : "Locked - unlocks at " + aura.unlockDescription());
         guiGraphics.renderComponentTooltip(this.font, List.of(Component.literal(aura.displayName()), Component.literal(status)), mouseX, mouseY);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   private record PerkNode(OneBlockPerk perk, float column, int row) {
   }

   private enum SettingToggle {
      PARTICLE_EFFECTS("Particle effects") {
         @Override
         boolean get() {
            return (Boolean)OneBlockClientConfig.PARTICLE_EFFECTS_ENABLED.get();
         }

         @Override
         void toggle() {
            OneBlockClientConfig.PARTICLE_EFFECTS_ENABLED.set(!this.get());
            OneBlockClientConfig.PARTICLE_EFFECTS_ENABLED.save();
         }
      },
      SOUND_EFFECTS("Sound effects") {
         @Override
         boolean get() {
            return (Boolean)OneBlockClientConfig.SOUND_EFFECTS_ENABLED.get();
         }

         @Override
         void toggle() {
            OneBlockClientConfig.SOUND_EFFECTS_ENABLED.set(!this.get());
            OneBlockClientConfig.SOUND_EFFECTS_ENABLED.save();
         }
      },
      ANNOUNCEMENT_POPUPS("Announcement pop-ups") {
         @Override
         boolean get() {
            return (Boolean)OneBlockClientConfig.ANNOUNCEMENT_POPUPS_ENABLED.get();
         }

         @Override
         void toggle() {
            OneBlockClientConfig.ANNOUNCEMENT_POPUPS_ENABLED.set(!this.get());
            OneBlockClientConfig.ANNOUNCEMENT_POPUPS_ENABLED.save();
         }
      };

      private final String label;

      SettingToggle(String label) {
         this.label = label;
      }

      String label() {
         return this.label;
      }

      abstract boolean get();

      abstract void toggle();
   }

   private enum Tab {
      PROGRESS("Progress"),
      ACHIEVEMENTS("Achievements"),
      PERKS("Perks"),
      STATS("Stats"),
      EVENT_LOG("Log"),
      SETTINGS("Settings");

      private final String label;

      Tab(String label) {
         this.label = label;
      }

      String label() {
         return this.label;
      }
   }
}
