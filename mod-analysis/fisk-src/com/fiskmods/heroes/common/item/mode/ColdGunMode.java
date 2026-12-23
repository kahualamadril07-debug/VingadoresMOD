package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.Locale;

public enum ColdGunMode {
   BEAM,
   GRENADE;

   public static final ModeState<ColdGunMode> STATE = ModeState.createGunMode(values(), ModItems.coldGun, "USE_COLD_GUN").set(4693503, 0, 119);

   ColdGunMode() {
   }

   public String getUnlocalizedName() {
      return "tooltip.cold_gun.mode." + this.name().toLowerCase(Locale.ROOT);
   }

   @Override
   public String toString() {
      return this.getUnlocalizedName();
   }
}
