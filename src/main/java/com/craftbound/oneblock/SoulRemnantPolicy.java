package com.craftbound.oneblock;

final class SoulRemnantPolicy {
   static final int MIN_HORIZONTAL_DISTANCE = 45;
   static final int MAX_HORIZONTAL_DISTANCE = 75;
   static final long LEGACY_STAGE_1_TICKS = 900L;
   static final long LEGACY_STAGE_2_TICKS = 3600L;
   static final long LEGACY_EXPIRY_TICKS = 7200L;
   static final long DEFAULT_STAGE_1_TICKS = 600L;
   static final long DEFAULT_STAGE_2_TICKS = 1200L;
   static final long DEFAULT_EXPIRY_TICKS = 1800L;
   static final long MILLIS_PER_TICK = 50L;

   private SoulRemnantPolicy() {
   }

   static RingOffset ringOffset(double angleUnit, double distanceUnit) {
      if (!Double.isFinite(angleUnit) || !Double.isFinite(distanceUnit)) {
         throw new IllegalArgumentException("Ring inputs must be finite");
      }

      double normalizedAngle = angleUnit - Math.floor(angleUnit);
      double normalizedDistance = Math.max(0.0, Math.min(Math.nextDown(1.0), distanceUnit));
      double angle = normalizedAngle * Math.PI * 2.0;
      // Keep half a block of rounding headroom so integer block coordinates remain
      // inside the advertised 45-75 block ring at every angle.
      double distance = MIN_HORIZONTAL_DISTANCE + 1.0
         + normalizedDistance * (MAX_HORIZONTAL_DISTANCE - MIN_HORIZONTAL_DISTANCE - 2.0);
      return new RingOffset((int)Math.round(Math.cos(angle) * distance), (int)Math.round(Math.sin(angle) * distance));
   }

   static boolean isInsideRing(int offsetX, int offsetZ) {
      long distanceSquared = (long)offsetX * offsetX + (long)offsetZ * offsetZ;
      return distanceSquared >= (long)MIN_HORIZONTAL_DISTANCE * MIN_HORIZONTAL_DISTANCE
         && distanceSquared <= (long)MAX_HORIZONTAL_DISTANCE * MAX_HORIZONTAL_DISTANCE;
   }

   static DecayTimes decayTimes(long stage1Ticks, long stage2Ticks, long expiryTicks) {
      if (stage1Ticks == LEGACY_STAGE_1_TICKS
         && stage2Ticks == LEGACY_STAGE_2_TICKS
         && expiryTicks == LEGACY_EXPIRY_TICKS) {
         return new DecayTimes(DEFAULT_STAGE_1_TICKS, DEFAULT_STAGE_2_TICKS, DEFAULT_EXPIRY_TICKS);
      }

      long safeExpiry = Math.max(3L, expiryTicks);
      long safeStage1 = Math.max(1L, Math.min(stage1Ticks, safeExpiry - 2L));
      long safeStage2 = Math.max(safeStage1 + 1L, Math.min(stage2Ticks, safeExpiry - 1L));
      return new DecayTimes(safeStage1, safeStage2, safeExpiry);
   }

   static long expiryEpochMillis(long nowEpochMillis, long lifetimeTicks) {
      long lifetimeMillis;
      try {
         lifetimeMillis = Math.multiplyExact(Math.max(1L, lifetimeTicks), MILLIS_PER_TICK);
      } catch (ArithmeticException ignored) {
         lifetimeMillis = Long.MAX_VALUE;
      }

      if (lifetimeMillis == Long.MAX_VALUE || nowEpochMillis > Long.MAX_VALUE - lifetimeMillis) {
         return Long.MAX_VALUE;
      }

      return nowEpochMillis + lifetimeMillis;
   }

   static long remainingTicks(long nowEpochMillis, long expiryEpochMillis) {
      if (expiryEpochMillis <= nowEpochMillis) {
         return 0L;
      }

      long remainingMillis = expiryEpochMillis - nowEpochMillis;
      return Math.max(1L, (remainingMillis + MILLIS_PER_TICK - 1L) / MILLIS_PER_TICK);
   }

   record RingOffset(int x, int z) {
   }

   record DecayTimes(long stage1Ticks, long stage2Ticks, long expiryTicks) {
   }
}
