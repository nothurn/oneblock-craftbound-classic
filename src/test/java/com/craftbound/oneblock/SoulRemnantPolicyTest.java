package com.craftbound.oneblock;

public final class SoulRemnantPolicyTest {
   public static void main(String[] args) {
      assertEquals(45, SoulRemnantPolicy.MIN_HORIZONTAL_DISTANCE, "minimum ring distance");
      assertEquals(75, SoulRemnantPolicy.MAX_HORIZONTAL_DISTANCE, "maximum ring distance");

      for (int angle = 0; angle < 1440; angle++) {
         for (int radius = 0; radius <= 100; radius++) {
            SoulRemnantPolicy.RingOffset offset = SoulRemnantPolicy.ringOffset(angle / 1440.0, radius / 101.0);
            if (!SoulRemnantPolicy.isInsideRing(offset.x(), offset.z())) {
               throw new AssertionError("sample escaped ring: " + offset);
            }
         }
      }

      SoulRemnantPolicy.DecayTimes migrated = SoulRemnantPolicy.decayTimes(900L, 3600L, 7200L);
      assertEquals(600L, migrated.stage1Ticks(), "legacy stage 1 migration");
      assertEquals(1200L, migrated.stage2Ticks(), "legacy stage 2 migration");
      assertEquals(1800L, migrated.expiryTicks(), "legacy expiry migration");

      SoulRemnantPolicy.DecayTimes custom = SoulRemnantPolicy.decayTimes(400L, 900L, 2400L);
      assertEquals(400L, custom.stage1Ticks(), "custom stage 1");
      assertEquals(900L, custom.stage2Ticks(), "custom stage 2");
      assertEquals(2400L, custom.expiryTicks(), "custom expiry");

      long now = 1_000_000L;
      long expiry = SoulRemnantPolicy.expiryEpochMillis(now, 1800L);
      assertEquals(1_090_000L, expiry, "absolute expiry");
      assertEquals(1800L, SoulRemnantPolicy.remainingTicks(now, expiry), "full countdown");
      assertEquals(0L, SoulRemnantPolicy.remainingTicks(expiry, expiry), "expired countdown");
      System.out.println("PASS SoulRemnantPolicyTest");
   }

   private static void assertEquals(long expected, long actual, String label) {
      if (expected != actual) {
         throw new AssertionError(label + ": expected " + expected + ", got " + actual);
      }
   }
}
