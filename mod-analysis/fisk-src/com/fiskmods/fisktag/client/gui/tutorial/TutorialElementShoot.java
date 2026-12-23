package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;

public class TutorialElementShoot extends TutorialElementKeybind {
   public TutorialElementShoot() {
      super(MC.field_71474_y.field_74312_F, "fisktag.tutorial.shoot");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(new ChatComponentTranslation("fisktag.tutorial.shoot.desc", new Object[0])), 80, 10);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.field_71439_g.func_70694_bm();
      return stack != null && ItemFTWeapon.get(stack) != null;
   }
}
