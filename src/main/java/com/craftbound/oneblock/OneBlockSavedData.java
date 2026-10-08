package com.craftbound.oneblock;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class OneBlockSavedData extends SavedData {
   private static final String DATA_NAME = "craftbound_oneblock";
   private static final String GENERATED_COUNT_KEY = "GeneratedCount";
   private static final String ONE_BLOCK_POS_KEY = "OneBlockPos";
   private static final String REWARD_CHEST_ACTIVE_KEY = "RewardChestActive";
   private static final String REWARD_CHEST_COUNT_KEY = "RewardChestCount";
   private static final String GRANTED_MILESTONES_KEY = "GrantedMilestones";
   private static final String CRAFTING_TABLES_GRANTED_KEY = "CraftingTablesGranted";
   private static final String ACTIVE_REWARD_CHEST_THEME_KEY = "ActiveRewardChestTheme";
   private static final String ACTIVE_REWARD_CHEST_REMAINING_COUNT_KEY = "ActiveRewardChestRemainingCount";
   private static final String COMPLETED_ACHIEVEMENTS_KEY = "CompletedAchievements";
   private static final String OBTAINED_CHEST_THEMES_KEY = "ObtainedChestThemes";
   private static final String DEATH_COUNT_KEY = "DeathCount";
   private static final String LIFETIME_GENERATED_COUNT_KEY = "LifetimeGeneratedCount";
   private static final String LONGEST_NO_DEATH_STREAK_KEY = "LongestNoDeathStreak";
   private static final String LAST_DEATH_GENERATED_COUNT_KEY = "LastDeathGeneratedCount";
   private static final String TOTAL_PLAY_TICKS_KEY = "TotalPlayTicks";
   private static final String MINIBOSSES_DEFEATED_KEY = "MinibossesDefeated";
   private static final String UNSPENT_PERK_POINTS_KEY = "UnspentPerkPoints";
   private static final String UNLOCKED_PERKS_KEY = "UnlockedPerks";
   private static final String PERK_TIERS_KEY = "PerkTiers";
   private static final String PERK_CATCH_UP_APPLIED_KEY = "PerkCatchUpApplied";
   private static final String ACHIEVEMENT_CATCH_UP_APPLIED_KEY = "AchievementCatchUpApplied";
   private static final String SELECTED_AURA_KEY = "SelectedAura";
   private static final String EVENT_LOG_KEY = "EventLog";
   private static final String LOG_TYPE_KEY = "Type";
   private static final String LOG_MESSAGE_KEY = "Message";
   private static final String LOG_GENERATED_COUNT_KEY = "GeneratedCount";
   private static final int MAX_EVENT_LOG_ENTRIES = 20;
   private static final String VOID_REMNANTS_KEY = "VoidRemnants";
   private static final String REMNANT_ID_KEY = "Id";
   private static final String REMNANT_PLAYER_KEY = "Player";
   private static final String REMNANT_DIMENSION_KEY = "Dimension";
   private static final String REMNANT_POS_KEY = "Pos";
   private static final String REMNANT_ITEMS_KEY = "Items";
   private static final String REMNANT_ACTIVE_KEY = "Active";
   private static final String REMNANT_CREATED_GAME_TIME_KEY = "CreatedGameTime";
   private static final String REMNANT_CREATED_EPOCH_MILLIS_KEY = "CreatedEpochMillis";
   private static final String REMNANT_EXPIRES_EPOCH_MILLIS_KEY = "ExpiresEpochMillis";
   private static final String REMNANT_DECAY_STAGE_KEY = "DecayStage";
   private static final Factory<OneBlockSavedData> FACTORY = new Factory<>(OneBlockSavedData::new, OneBlockSavedData::load);
   private long generatedCount;
   private BlockPos oneBlockPos;
   private boolean rewardChestActive;
   private long rewardChestCount = -1L;
   private final Set<Long> grantedMilestoneCounts = new HashSet<>();
   private int craftingTablesGranted;
   private String activeRewardChestTheme;
   private int activeRewardChestRemainingCount;
   private final Set<String> completedAchievementIds = new HashSet<>();
   private final Set<String> obtainedChestThemes = new HashSet<>();
   private int deathCount;
   private long lifetimeGeneratedCount;
   private long longestNoDeathStreak;
   private long lastDeathGeneratedCount;
   private long totalPlayTicks;
   private int minibossesDefeated;
   private int unspentPerkPoints;
   private boolean perkCatchUpApplied;
   private boolean achievementCatchUpApplied;
   private final Map<String, Integer> perkTiers = new HashMap<>();
   private String selectedAuraId = OneBlockAura.GOLDEN_SPARKLE.name();
   private final Deque<OneBlockLogEntry> eventLog = new ArrayDeque<>();
   private final Map<UUID, OneBlockSavedData.VoidRemnant> voidRemnants = new HashMap<>();

   public static OneBlockSavedData get(ServerLevel level) {
      return (OneBlockSavedData)level.getDataStorage().computeIfAbsent(FACTORY, "craftbound_oneblock");
   }

   private static OneBlockSavedData load(CompoundTag tag, Provider registries) {
      OneBlockSavedData data = new OneBlockSavedData();
      data.generatedCount = tag.getLong("GeneratedCount");
      if (tag.contains("OneBlockPos")) {
         data.oneBlockPos = BlockPos.of(tag.getLong("OneBlockPos"));
      }

      data.rewardChestActive = tag.getBoolean("RewardChestActive");
      data.rewardChestCount = tag.contains("RewardChestCount") ? tag.getLong("RewardChestCount") : -1L;
      data.craftingTablesGranted = tag.getInt("CraftingTablesGranted");
      data.activeRewardChestTheme = tag.contains("ActiveRewardChestTheme") ? tag.getString("ActiveRewardChestTheme") : null;
      data.activeRewardChestRemainingCount = tag.getInt("ActiveRewardChestRemainingCount");
      data.deathCount = tag.getInt("DeathCount");
      data.lifetimeGeneratedCount = tag.contains("LifetimeGeneratedCount") ? tag.getLong("LifetimeGeneratedCount") : data.generatedCount;
      data.longestNoDeathStreak = tag.getLong("LongestNoDeathStreak");
      data.lastDeathGeneratedCount = tag.contains("LastDeathGeneratedCount") ? tag.getLong("LastDeathGeneratedCount") : data.generatedCount;
      data.totalPlayTicks = tag.getLong("TotalPlayTicks");
      data.minibossesDefeated = tag.getInt("MinibossesDefeated");
      data.unspentPerkPoints = tag.getInt("UnspentPerkPoints");
      if (tag.contains("PerkTiers")) {
         CompoundTag perkTiersTag = tag.getCompound("PerkTiers");

         for (String perkName : perkTiersTag.getAllKeys()) {
            int tier = perkTiersTag.getInt(perkName);
            if (tier > 0) {
               data.perkTiers.put(perkName, tier);
            }
         }
      } else if (tag.contains("UnlockedPerks")) {
         ListTag unlockedPerks = tag.getList("UnlockedPerks", 8);

         for (int i = 0; i < unlockedPerks.size(); i++) {
            String perkName = unlockedPerks.getString(i);

            try {
               data.perkTiers.put(perkName, OneBlockPerk.valueOf(perkName).maxTier());
            } catch (IllegalArgumentException var11) {
            }
         }
      }

      data.perkCatchUpApplied = tag.getBoolean("PerkCatchUpApplied");
      if (!data.perkCatchUpApplied) {
         int earnedPoints = OneBlockPerks.countEarnedMilestonesAtOrBelow(data.generatedCount);
         int accountedPoints = data.unspentPerkPoints + data.perkTiers.values().stream().mapToInt(Integer::intValue).sum();
         if (earnedPoints > accountedPoints) {
            int missingPoints = earnedPoints - accountedPoints;
            data.unspentPerkPoints += missingPoints;
            data.addLogEntry(
               new OneBlockLogEntry(
                  OneBlockLogEntry.LogType.PERK,
                  "Retroactively granted " + missingPoints + " perk point" + (missingPoints == 1 ? "" : "s"),
                  data.generatedCount
               )
            );
         }

         data.perkCatchUpApplied = true;
         data.setDirty();
      }

      if (tag.contains("SelectedAura")) {
         data.selectedAuraId = tag.getString("SelectedAura");
      }

      if (tag.contains("GrantedMilestones")) {
         ListTag grantedMilestones = tag.getList("GrantedMilestones", 3);

         for (int i = 0; i < grantedMilestones.size(); i++) {
            data.grantedMilestoneCounts.add((long)grantedMilestones.getInt(i));
         }
      }

      if (tag.contains("CompletedAchievements")) {
         ListTag completedAchievements = tag.getList("CompletedAchievements", 8);

         for (int i = 0; i < completedAchievements.size(); i++) {
            data.completedAchievementIds.add(completedAchievements.getString(i));
         }
      }

      data.achievementCatchUpApplied = tag.getBoolean("AchievementCatchUpApplied");
      if (!data.achievementCatchUpApplied) {
         for (OneBlockPhase phase : OneBlockPhase.values()) {
            if (data.generatedCount >= phase.startCount()) {
               Optional<OneBlockAchievement> achievement = OneBlockAchievement.forPhase(phase);
               if (achievement.isPresent() && data.grantAchievement(achievement.get().name())) {
                  data.addLogEntry(
                     new OneBlockLogEntry(
                        OneBlockLogEntry.LogType.ACHIEVEMENT, "Retroactively granted: " + achievement.get().displayName(), data.generatedCount
                     )
                  );
               }
            }
         }

         data.achievementCatchUpApplied = true;
         data.setDirty();
      }

      if (tag.contains("ObtainedChestThemes")) {
         ListTag obtainedThemes = tag.getList("ObtainedChestThemes", 8);

         for (int i = 0; i < obtainedThemes.size(); i++) {
            data.obtainedChestThemes.add(obtainedThemes.getString(i));
         }
      }

      if (tag.contains("EventLog")) {
         ListTag eventLog = tag.getList("EventLog", 10);

         for (int i = 0; i < eventLog.size(); i++) {
            CompoundTag entryTag = eventLog.getCompound(i);

            try {
               OneBlockLogEntry.LogType type = OneBlockLogEntry.LogType.valueOf(entryTag.getString("Type"));
               data.eventLog.addLast(new OneBlockLogEntry(type, entryTag.getString("Message"), entryTag.getLong("GeneratedCount")));
            } catch (IllegalArgumentException var10) {
            }
         }
      }

      if (tag.contains("VoidRemnants")) {
         ListTag remnantList = tag.getList("VoidRemnants", 10);

         for (int i = 0; i < remnantList.size(); i++) {
            CompoundTag remnantTag = remnantList.getCompound(i);
            if (remnantTag.hasUUID("Player") && remnantTag.contains("Pos")) {
               List<ItemStack> items = new ArrayList<>();
               ListTag itemList = remnantTag.getList("Items", 10);

               for (int itemIndex = 0; itemIndex < itemList.size(); itemIndex++) {
                  ItemStack stack = ItemStack.parseOptional(registries, itemList.getCompound(itemIndex));
                  if (!stack.isEmpty()) {
                     items.add(stack);
                  }
               }

               if (!items.isEmpty() || remnantTag.getBoolean("Active")) {
                   UUID ownerId = remnantTag.getUUID("Player");
                   BlockPos pos = BlockPos.of(remnantTag.getLong("Pos"));
                   long createdGameTime = remnantTag.getLong("CreatedGameTime");
                   UUID remnantId = remnantTag.hasUUID("Id")
                      ? remnantTag.getUUID("Id")
                      : legacyRemnantId(ownerId, remnantTag.getString("Dimension"), pos, createdGameTime);
                   data.voidRemnants.put(
                      remnantId,
                      new OneBlockSavedData.VoidRemnant(
                         ownerId,
                         remnantTag.getString("Dimension"),
                         pos,
                         items,
                         !remnantTag.contains("Active") || remnantTag.getBoolean("Active"),
                         createdGameTime,
                         remnantTag.getLong("CreatedEpochMillis"),
                         remnantTag.getLong("ExpiresEpochMillis"),
                         remnantTag.getInt("DecayStage")
                      )
                   );
               }
            }
         }
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putLong("GeneratedCount", this.generatedCount);
      if (this.oneBlockPos != null) {
         tag.putLong("OneBlockPos", this.oneBlockPos.asLong());
      }

      tag.putBoolean("RewardChestActive", this.rewardChestActive);
      tag.putLong("RewardChestCount", this.rewardChestCount);
      tag.putInt("CraftingTablesGranted", this.craftingTablesGranted);
      if (this.activeRewardChestTheme != null) {
         tag.putString("ActiveRewardChestTheme", this.activeRewardChestTheme);
      }

      tag.putInt("ActiveRewardChestRemainingCount", this.activeRewardChestRemainingCount);
      tag.putInt("DeathCount", this.deathCount);
      tag.putLong("LifetimeGeneratedCount", this.lifetimeGeneratedCount);
      tag.putLong("LongestNoDeathStreak", this.longestNoDeathStreak);
      tag.putLong("LastDeathGeneratedCount", this.lastDeathGeneratedCount);
      tag.putLong("TotalPlayTicks", this.totalPlayTicks);
      tag.putInt("MinibossesDefeated", this.minibossesDefeated);
      tag.putInt("UnspentPerkPoints", this.unspentPerkPoints);
      tag.putBoolean("PerkCatchUpApplied", this.perkCatchUpApplied);
      tag.putBoolean("AchievementCatchUpApplied", this.achievementCatchUpApplied);
      CompoundTag perkTiersTag = new CompoundTag();

      for (Entry<String, Integer> entry : this.perkTiers.entrySet()) {
         perkTiersTag.putInt(entry.getKey(), entry.getValue());
      }

      tag.put("PerkTiers", perkTiersTag);
      tag.putString("SelectedAura", this.selectedAuraId);
      ListTag grantedMilestones = new ListTag();

      for (Long milestoneCount : this.grantedMilestoneCounts) {
         grantedMilestones.add(IntTag.valueOf(milestoneCount.intValue()));
      }

      tag.put("GrantedMilestones", grantedMilestones);
      ListTag completedAchievements = new ListTag();

      for (String achievementId : this.completedAchievementIds) {
         completedAchievements.add(StringTag.valueOf(achievementId));
      }

      tag.put("CompletedAchievements", completedAchievements);
      ListTag obtainedThemes = new ListTag();

      for (String themeName : this.obtainedChestThemes) {
         obtainedThemes.add(StringTag.valueOf(themeName));
      }

      tag.put("ObtainedChestThemes", obtainedThemes);
      ListTag eventLogTag = new ListTag();

      for (OneBlockLogEntry entry : this.eventLog) {
         CompoundTag entryTag = new CompoundTag();
         entryTag.putString("Type", entry.type().name());
         entryTag.putString("Message", entry.message());
         entryTag.putLong("GeneratedCount", entry.generatedCountAtTime());
         eventLogTag.add(entryTag);
      }

      tag.put("EventLog", eventLogTag);
      ListTag remnantList = new ListTag();

      for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : this.voidRemnants.entrySet()) {
         CompoundTag remnantTag = new CompoundTag();
         remnantTag.putUUID("Id", entry.getKey());
         remnantTag.putUUID("Player", entry.getValue().ownerId());
         remnantTag.putString("Dimension", entry.getValue().dimensionId());
         remnantTag.putLong("Pos", entry.getValue().pos().asLong());
         remnantTag.putBoolean("Active", entry.getValue().active());
         remnantTag.putLong("CreatedGameTime", entry.getValue().createdGameTime());
         remnantTag.putLong("CreatedEpochMillis", entry.getValue().createdEpochMillis());
         remnantTag.putLong("ExpiresEpochMillis", entry.getValue().expiresEpochMillis());
         remnantTag.putInt("DecayStage", entry.getValue().decayStage());
         ListTag itemList = new ListTag();

         for (ItemStack stack : entry.getValue().items()) {
            if (!stack.isEmpty() && stack.saveOptional(registries) instanceof CompoundTag stackTag) {
               itemList.add(stackTag);
            }
         }

         remnantTag.put("Items", itemList);
         remnantList.add(remnantTag);
      }

      tag.put("VoidRemnants", remnantList);
      return tag;
   }

   public Optional<BlockPos> getOneBlockPos() {
      return Optional.ofNullable(this.oneBlockPos);
   }

   public boolean isOneBlock(BlockPos pos) {
      return this.oneBlockPos != null && this.oneBlockPos.equals(pos);
   }

   public void setOneBlockPos(BlockPos pos) {
      this.oneBlockPos = pos.immutable();
      this.clearRewardChest();
      this.setDirty();
   }

   public long getGeneratedCount() {
      return this.generatedCount;
   }

   public long incrementGeneratedCount() {
      this.generatedCount++;
      this.lifetimeGeneratedCount++;
      this.setDirty();
      return this.generatedCount;
   }

   public void setGeneratedCount(long generatedCount) {
      this.generatedCount = Math.max(0L, generatedCount);
      this.clearRewardChest();
      this.setDirty();
   }

   public void resetGeneratedCount() {
      this.generatedCount = 0L;
      this.rewardChestActive = false;
      this.rewardChestCount = -1L;
      this.grantedMilestoneCounts.clear();
      this.craftingTablesGranted = 0;
      this.setDirty();
   }

   public int getCraftingTablesGranted() {
      return this.craftingTablesGranted;
   }

   public void incrementCraftingTablesGranted() {
      this.craftingTablesGranted++;
      this.setDirty();
   }

   public boolean isRewardChestActive() {
      return this.rewardChestActive;
   }

   public void beginRewardChest(long generatedCount) {
      this.rewardChestActive = true;
      this.rewardChestCount = generatedCount;
      this.setDirty();
   }

   public void clearRewardChest() {
      if (this.rewardChestActive || this.rewardChestCount != -1L) {
         this.rewardChestActive = false;
         this.rewardChestCount = -1L;
         this.setDirty();
      }

      if (this.activeRewardChestTheme != null) {
         this.activeRewardChestTheme = null;
         this.activeRewardChestRemainingCount = 0;
         this.setDirty();
      }
   }

   public Optional<String> getActiveRewardChestTheme() {
      return Optional.ofNullable(this.activeRewardChestTheme);
   }

   public void setActiveRewardChestTheme(String themeName, int itemCount) {
      this.activeRewardChestTheme = themeName;
      this.activeRewardChestRemainingCount = itemCount;
      this.setDirty();
   }

   public int getActiveRewardChestRemainingCount() {
      return this.activeRewardChestRemainingCount;
   }

   public void setActiveRewardChestRemainingCount(int itemCount) {
      this.activeRewardChestRemainingCount = itemCount;
      this.setDirty();
   }

   public boolean hasAchievement(String achievementId) {
      return this.completedAchievementIds.contains(achievementId);
   }

   public boolean grantAchievement(String achievementId) {
      if (this.completedAchievementIds.add(achievementId)) {
         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   public boolean markChestThemeObtained(String themeName) {
      if (this.obtainedChestThemes.add(themeName)) {
         this.setDirty();
         return true;
      } else {
         return false;
      }
   }

   public int getObtainedChestThemeCount() {
      return this.obtainedChestThemes.size();
   }

   public int getDeathCount() {
      return this.deathCount;
   }

   public long getLifetimeGeneratedCount() {
      return this.lifetimeGeneratedCount;
   }

   public long getLongestNoDeathStreak() {
      return this.longestNoDeathStreak;
   }

   public long getTotalPlayTicks() {
      return this.totalPlayTicks;
   }

   public void incrementPlayTicks() {
      this.totalPlayTicks++;
      this.setDirty();
   }

   public int getMinibossesDefeated() {
      return this.minibossesDefeated;
   }

   public void incrementMinibossesDefeated() {
      this.minibossesDefeated++;
      this.setDirty();
   }

   public int getPerkTier(String perkId) {
      return this.perkTiers.getOrDefault(perkId, 0);
   }

   public boolean hasPerk(String perkId) {
      return this.getPerkTier(perkId) > 0;
   }

   public int getUnspentPerkPoints() {
      return this.unspentPerkPoints;
   }

   public void addPerkPoint() {
      this.unspentPerkPoints++;
      this.setDirty();
   }

   public int claimNextPerkTier(String perkId, int maxTier) {
      int currentTier = this.getPerkTier(perkId);
      if (this.unspentPerkPoints > 0 && currentTier < maxTier) {
         int newTier = currentTier + 1;
         this.unspentPerkPoints--;
         this.perkTiers.put(perkId, newTier);
         this.setDirty();
         return newTier;
      } else {
         return -1;
      }
   }

   public String getSelectedAuraId() {
      return this.selectedAuraId;
   }

   public void setSelectedAuraId(String auraId) {
      this.selectedAuraId = auraId;
      this.setDirty();
   }

   public void addLogEntry(OneBlockLogEntry entry) {
      this.eventLog.addLast(entry);

      while (this.eventLog.size() > 20) {
         this.eventLog.removeFirst();
      }

      this.setDirty();
   }

   public List<OneBlockLogEntry> getEventLog() {
      return new ArrayList<>(this.eventLog);
   }

   public void recordDeath() {
      long streak = this.generatedCount - this.lastDeathGeneratedCount;
      if (streak > this.longestNoDeathStreak) {
         this.longestNoDeathStreak = streak;
      }

      this.lastDeathGeneratedCount = this.generatedCount;
      this.deathCount++;
      this.setDirty();
   }

   public boolean hasGrantedMilestone(long milestoneCount) {
      return this.grantedMilestoneCounts.contains(milestoneCount);
   }

   public void markMilestoneGranted(long milestoneCount) {
      if (this.grantedMilestoneCounts.add(milestoneCount)) {
         this.setDirty();
      }
   }

   public Optional<OneBlockSavedData.VoidRemnant> getVoidRemnant(UUID remnantId) {
      OneBlockSavedData.VoidRemnant remnant = this.voidRemnants.get(remnantId);
      return remnant == null ? Optional.empty() : Optional.of(remnant.copy());
   }

   public Map<UUID, OneBlockSavedData.VoidRemnant> getVoidRemnantsForPlayer(UUID playerId) {
      Map<UUID, OneBlockSavedData.VoidRemnant> remnants = new HashMap<>();
      for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : this.voidRemnants.entrySet()) {
         if (entry.getValue().ownerId().equals(playerId)) {
            remnants.put(entry.getKey(), entry.getValue().copy());
         }
      }
      return remnants;
   }

   public Map<UUID, OneBlockSavedData.VoidRemnant> getVoidRemnants() {
      Map<UUID, OneBlockSavedData.VoidRemnant> remnants = new HashMap<>();

      for (Entry<UUID, OneBlockSavedData.VoidRemnant> entry : this.voidRemnants.entrySet()) {
         remnants.put(entry.getKey(), entry.getValue().copy());
      }

      return remnants;
   }

   public UUID addVoidRemnant(
      UUID playerId,
      String dimensionId,
      BlockPos pos,
      List<ItemStack> items,
      long createdGameTime,
      long createdEpochMillis,
      long expiresEpochMillis
   ) {
      List<ItemStack> storedItems = copyStacks(items);
      storedItems.removeIf(ItemStack::isEmpty);
      if (storedItems.isEmpty()) {
         throw new IllegalArgumentException("A soul remnant must contain at least one item");
      }

      UUID remnantId;
      do {
         remnantId = UUID.randomUUID();
      } while (this.voidRemnants.containsKey(remnantId));
      this.voidRemnants.put(
         remnantId,
         new OneBlockSavedData.VoidRemnant(
            playerId, dimensionId, pos.immutable(), storedItems, true, createdGameTime, createdEpochMillis, expiresEpochMillis, 0
         )
      );
      this.setDirty();
      return remnantId;
   }

   public void updateVoidRemnantDecay(UUID remnantId, List<ItemStack> remainingItems, int newStage) {
      OneBlockSavedData.VoidRemnant remnant = this.voidRemnants.get(remnantId);
      if (remnant != null) {
         List<ItemStack> storedItems = copyStacks(remainingItems);
         storedItems.removeIf(ItemStack::isEmpty);
         this.voidRemnants
            .put(
               remnantId,
               new OneBlockSavedData.VoidRemnant(
                  remnant.ownerId(), remnant.dimensionId(), remnant.pos(), storedItems, remnant.active(), remnant.createdGameTime(),
                  remnant.createdEpochMillis(), remnant.expiresEpochMillis(), newStage
               )
             );
         this.setDirty();
      }
   }

   public void initializeVoidRemnantTimes(UUID remnantId, long createdEpochMillis, long expiresEpochMillis) {
      OneBlockSavedData.VoidRemnant remnant = this.voidRemnants.get(remnantId);
      if (remnant != null && (remnant.createdEpochMillis() <= 0L || remnant.expiresEpochMillis() <= 0L)) {
         this.voidRemnants.put(
            remnantId,
            new OneBlockSavedData.VoidRemnant(
               remnant.ownerId(), remnant.dimensionId(), remnant.pos(), remnant.items(), remnant.active(), remnant.createdGameTime(),
               createdEpochMillis, expiresEpochMillis, remnant.decayStage()
            )
         );
         this.setDirty();
      }
   }

   public Optional<OneBlockSavedData.VoidRemnant> takeVoidRemnant(UUID remnantId) {
      OneBlockSavedData.VoidRemnant removed = this.voidRemnants.remove(remnantId);
      if (removed != null) {
         this.setDirty();
         return Optional.of(removed.copy());
      }
      return Optional.empty();
   }

   public int clearVoidRemnants(UUID playerId) {
      int previousSize = this.voidRemnants.size();
      this.voidRemnants.entrySet().removeIf(entry -> entry.getValue().ownerId().equals(playerId));
      int removed = previousSize - this.voidRemnants.size();
      if (removed > 0) this.setDirty();
      return removed;
   }

   public void clearAllVoidRemnants() {
      if (!this.voidRemnants.isEmpty()) {
         this.voidRemnants.clear();
         this.setDirty();
      }
   }

   public int getActiveVoidRemnantCount() {
      return this.voidRemnants.size();
   }

   public int getActiveVoidRemnantCount(UUID playerId) {
      int count = 0;
      for (OneBlockSavedData.VoidRemnant remnant : this.voidRemnants.values()) {
         if (remnant.ownerId().equals(playerId)) count++;
      }
      return count;
   }

   private static List<ItemStack> copyStacks(List<ItemStack> stacks) {
      List<ItemStack> copies = new ArrayList<>();

      for (ItemStack stack : stacks) {
         copies.add(stack.copy());
      }

      return copies;
   }

   private static UUID legacyRemnantId(UUID ownerId, String dimensionId, BlockPos pos, long createdGameTime) {
      String identity = ownerId + "|" + dimensionId + "|" + pos.asLong() + "|" + createdGameTime;
      return UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8));
   }

   public record VoidRemnant(
      UUID ownerId,
      String dimensionId,
      BlockPos pos,
      List<ItemStack> items,
      boolean active,
      long createdGameTime,
      long createdEpochMillis,
      long expiresEpochMillis,
      int decayStage
   ) {
      public int itemCount() {
         int count = 0;

         for (ItemStack stack : this.items) {
            count += stack.getCount();
         }

         return count;
      }

      private OneBlockSavedData.VoidRemnant copy() {
         return new OneBlockSavedData.VoidRemnant(
            this.ownerId, this.dimensionId, this.pos, OneBlockSavedData.copyStacks(this.items), this.active, this.createdGameTime,
            this.createdEpochMillis, this.expiresEpochMillis, this.decayStage
         );
      }
   }
}
