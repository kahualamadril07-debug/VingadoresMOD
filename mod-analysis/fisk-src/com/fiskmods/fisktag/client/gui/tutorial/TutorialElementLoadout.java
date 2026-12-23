package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.fisktag.util.FTHelper;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ChatComponentTranslation;

public class TutorialElementLoadout extends TutorialElementKeybind {
   private int duration;

   public TutorialElementLoadout() {
      super(MC.field_71474_y.field_151445_Q, "fisktag.tutorial.loadout");
      this.child = TutorialElementTimed.wrap(new TutorialElementText(new ChatComponentTranslation("fisktag.tutorial.loadout.desc", new Object[0])), 120, 20);
   }

   @Override
   public boolean shouldTrigger(TutorialHandler handler) {
      return FTHelper.isGameInProgress(MC.field_71441_e);
   }

   @Override
   public void onUpdate() {
      if (GameSettings.func_100015_a(MC.field_71474_y.field_151445_Q)) {
         this.duration++;
      } else {
         if (this.duration > 4) {
            this.close();
         }

         this.duration = 0;
      }
   }
}
