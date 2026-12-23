package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.item.ItemStack;

public class TutorialElementScope extends TutorialElementKeybind {
   private int duration;

   public TutorialElementScope() {
      super(MC.field_71474_y.field_74313_G, "fisktag.tutorial.scope");
      this.closeTimeout = 10;
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.field_71439_g.func_70694_bm();
      return stack != null && FiskTagWeapon.get(stack).map(FiskTagWeapon::getScope).isPresent();
   }

   @Override
   public void onUpdate() {
      if (GameSettings.func_100015_a(MC.field_71474_y.field_74313_G)) {
         this.duration++;
      } else {
         this.duration = 0;
      }

      if (this.duration > 10) {
         this.close();
      }
   }
}
