package com.craftbound.oneblock;

public record OneBlockLogEntry(OneBlockLogEntry.LogType type, String message, long generatedCountAtTime) {
   public enum LogType {
      PHASE,
      MILESTONE,
      CHEST,
      ACHIEVEMENT,
      WAVE,
      ANIMAL,
      TRADER,
      METEOR,
      MINIBOSS,
      PERK,
      REMNANT;
   }
}
