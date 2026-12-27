// Port fiel de Beretta93RMode (1.7.10): modo de tiro da Beretta 93R (rajada/single).
package com.fiskmods.heroes.common.item.mode;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.Locale;

public enum Beretta93RMode {
   BURST(1.0F),
   SINGLE(0.4F);

   public static final ModeState<Beretta93RMode> STATE = ModeState.createGunMode(values(), ModItems.beretta93r, "USE_GUN").set(8487366, 54, 119);
   public float cooldown;

   Beretta93RMode(float cooldown) {
      this.cooldown = cooldown;
   }

   public String getUnlocalizedName() {
      return "tooltip.beretta_93r.mode." + this.name().toLowerCase(Locale.ROOT);
   }

   @Override
   public String toString() {
      return this.getUnlocalizedName();
   }
}
