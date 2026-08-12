package com.craftbound.oneblock;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

public enum OneBlockAura {
   GOLDEN_SPARKLE(null, "Golden Sparkle", ParticleTypes.END_ROD, 4, 0.18, 0.08, 0.18, 0.01, 1.05),
   VERDANT_BLOOM(OneBlockMilestone.FARMING_STARTER, "Verdant Bloom", ParticleTypes.HAPPY_VILLAGER, 3, 0.25, 0.15, 0.25, 0.0, 1.0),
   FROSTBOUND_AURA(OneBlockMilestone.SNOW_TAIGA, "Frostbound Aura", ParticleTypes.SNOWFLAKE, 5, 0.3, 0.2, 0.3, 0.02, 1.1),
   ENDER_CORONA(OneBlockMilestone.END_STARTER, "Ender Corona", ParticleTypes.PORTAL, 6, 0.35, 0.25, 0.35, 0.3, 1.0),
   DRAGONS_FAVOR(OneBlockMilestone.ENDGAME_REWARD, "Dragon's Favor", ParticleTypes.DRAGON_BREATH, 2, 0.2, 0.1, 0.2, 0.005, 1.2);

   private final OneBlockMilestone unlockMilestone;
   private final String displayName;
   private final SimpleParticleType particleType;
   private final int count;
   private final double xSpread;
   private final double ySpread;
   private final double zSpread;
   private final double speed;
   private final double yOffset;

   OneBlockAura(
      OneBlockMilestone unlockMilestone,
      String displayName,
      SimpleParticleType particleType,
      int count,
      double xSpread,
      double ySpread,
      double zSpread,
      double speed,
      double yOffset
   ) {
      this.unlockMilestone = unlockMilestone;
      this.displayName = displayName;
      this.particleType = particleType;
      this.count = count;
      this.xSpread = xSpread;
      this.ySpread = ySpread;
      this.zSpread = zSpread;
      this.speed = speed;
      this.yOffset = yOffset;
   }

   public String displayName() {
      return this.displayName;
   }

   public SimpleParticleType particleType() {
      return this.particleType;
   }

   public int count() {
      return this.count;
   }

   public double xSpread() {
      return this.xSpread;
   }

   public double ySpread() {
      return this.ySpread;
   }

   public double zSpread() {
      return this.zSpread;
   }

   public double speed() {
      return this.speed;
   }

   public double yOffset() {
      return this.yOffset;
   }

   public boolean isUnlocked(OneBlockSavedData data) {
      return this.unlockMilestone == null || data.hasGrantedMilestone(this.unlockMilestone.threshold());
   }

   public String unlockDescription() {
      return this.unlockMilestone == null ? "Always available" : this.unlockMilestone.displayName() + " (" + this.unlockMilestone.threshold() + " blocks)";
   }

   public static OneBlockAura resolveSelected(OneBlockSavedData data) {
      try {
         OneBlockAura aura = valueOf(data.getSelectedAuraId());
         return aura.isUnlocked(data) ? aura : GOLDEN_SPARKLE;
      } catch (IllegalArgumentException unknown) {
         return GOLDEN_SPARKLE;
      }
   }
}
