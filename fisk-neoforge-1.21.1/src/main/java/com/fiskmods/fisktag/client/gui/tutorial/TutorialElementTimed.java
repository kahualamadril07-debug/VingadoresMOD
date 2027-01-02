package com.fiskmods.fisktag.client.gui.tutorial;

import net.minecraft.client.gui.GuiGraphics;

/** Port fiel de TutorialElementTimed (fisktag 1.7.10): embrulha um passo com duração fixa. */
public class TutorialElementTimed extends TutorialElement {
   private final TutorialElement element;
   private final int duration;
   private int time;

   private TutorialElementTimed(TutorialElement element, int duration, int timeout) {
      this.element = element;
      this.duration = duration;
      this.closeTimeout = timeout;
   }

   @Override
   public void render(GuiGraphics graphics, int width, int height, float partialTicks) {
      this.element.render(graphics, width, height, partialTicks);
   }

   @Override
   public void onUpdate() {
      this.element.tick();
      if (++this.time > this.duration) {
         this.close();
      }

      if (this.isClosed()) {
         this.element.close();
      }
   }

   public static TutorialElement wrap(TutorialElement element, int duration, int timeout) {
      return new TutorialElementTimed(element, duration, timeout);
   }
}
