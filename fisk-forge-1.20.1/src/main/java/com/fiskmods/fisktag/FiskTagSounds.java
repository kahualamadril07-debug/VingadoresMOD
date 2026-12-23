package com.fiskmods.fisktag;

import java.util.Locale;

public enum FiskTagSounds {
   EXPLODE,
   LOADOUT_CLICK,
   LOADOUT_CLOSE,
   LOADOUT_HOVER,
   LOADOUT_OPEN;

   private final String name = "fisktag:" + this.name().toLowerCase(Locale.ROOT).replace('_', '.');

   FiskTagSounds() {
   }

   @Override
   public String toString() {
      return this.name;
   }
}
