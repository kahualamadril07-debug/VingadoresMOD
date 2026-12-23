package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.util.FTHelper;
import net.minecraft.client.Options;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;

public class TutorialElementLoadout extends TutorialElementKeybind {
   private int duration;

   public TutorialElementLoadout() {
      super(MC.gameSettings.keyBindInventory, "fisktag.tutorial.loadout");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(new ChatComponentTranslation("fisktag.tutorial.loadout.desc", new Object[0])), 120, 20);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      return FTHelper.isGameInProgress(MC.theWorld);
   }

   @Override
   public void onUpdate() {
      if (GameSettings.isKeyDown(MC.gameSettings.keyBindInventory)) {
         this.duration++;
      } else {
         if (this.duration > 4) {
            this.close();
         }

         this.duration = 0;
      }
   }
}
