package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.util.FTHelper;
import net.minecraft.network.chat.Component;

/** Port fiel de TutorialElementLoadout (fisktag 1.7.10): passo de abrir o loadout (Tab). */
public class TutorialElementLoadout extends TutorialElementKeybind {
   private int duration;

   public TutorialElementLoadout() {
      super(MC.options.keyPlayerList, "fisktag.tutorial.loadout");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(Component.translatable("fisktag.tutorial.loadout.desc")), 120, 20);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      return FTHelper.isGameInProgress(MC.level);
   }

   @Override
   public void onUpdate() {
      if (MC.options.keyPlayerList.isDown()) {
         this.duration++;
      } else {
         if (this.duration > 4) {
            this.close();
         }

         this.duration = 0;
      }
   }
}
