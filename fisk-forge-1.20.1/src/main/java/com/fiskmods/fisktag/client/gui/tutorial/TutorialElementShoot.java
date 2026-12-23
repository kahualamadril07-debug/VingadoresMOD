package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;

public class TutorialElementShoot extends TutorialElementKeybind {
   public TutorialElementShoot() {
      super(MC.gameSettings.keyBindAttack, "fisktag.tutorial.shoot");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(new ChatComponentTranslation("fisktag.tutorial.shoot.desc", new Object[0])), 80, 10);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.thePlayer.getMainHandItem();
      return stack != null && ItemFTWeapon.get(stack) != null;
   }
}
