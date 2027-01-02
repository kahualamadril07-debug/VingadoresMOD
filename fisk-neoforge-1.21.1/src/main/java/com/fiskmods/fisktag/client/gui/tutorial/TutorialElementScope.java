package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import net.minecraft.world.item.ItemStack;

/** Port fiel de TutorialElementScope (fisktag 1.7.10): passo de mirar com mira (scope). */
public class TutorialElementScope extends TutorialElementKeybind {
   private int duration;

   public TutorialElementScope() {
      super(MC.options.keyUse, "fisktag.tutorial.scope");
      this.closeTimeout = 10;
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.player.getMainHandItem();
      return stack != null && FiskTagWeapon.get(stack).map(w -> w.getScope() != null).orElse(false);
   }

   @Override
   public void onUpdate() {
      if (MC.options.keyUse.isDown()) {
         this.duration++;
      } else {
         this.duration = 0;
      }

      if (this.duration > 10) {
         this.close();
      }
   }
}
