package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import net.minecraft.client.Options;
import net.minecraft.world.item.ItemStack;

public class TutorialElementScope extends TutorialElementKeybind {
   private int duration;

   public TutorialElementScope() {
      super(MC.gameSettings.keyBindUseItem, "fisktag.tutorial.scope");
      this.closeTimeout = 10;
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.player.getMainHandItem();
      return stack != null && FiskTagWeapon.get(stack).map(FiskTagWeapon::getScope).isPresent();
   }

   @Override
   public void onUpdate() {
      if (GameSettings.isKeyDown(MC.gameSettings.keyBindUseItem)) {
         this.duration++;
      } else {
         this.duration = 0;
      }

      if (this.duration > 10) {
         this.close();
      }
   }
}
