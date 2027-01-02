package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Port fiel de TutorialElementShoot (fisktag 1.7.10): passo de atirar com arma FT. */
public class TutorialElementShoot extends TutorialElementKeybind {
   public TutorialElementShoot() {
      super(MC.options.keyAttack, "fisktag.tutorial.shoot");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(Component.translatable("fisktag.tutorial.shoot.desc")), 80, 10);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      ItemStack stack = MC.player.getMainHandItem();
      return stack != null && ItemFTWeapon.get(stack) != null;
   }
}
