// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

import com.fiskmods.gameboii.graphics.AbstractFormattedText;
import com.fiskmods.gameboii.graphics.screen.ScreenDialogue;
import java.util.function.Consumer;

public class Dialogue {
   public final Dialogue prev;
   public final DialogueSpeaker speaker;
   public final AbstractFormattedText[] text;
   private Dialogue next;
   private Consumer<ScreenDialogue> action;

   public Dialogue(DialogueSpeaker speaker, Dialogue prev, AbstractFormattedText... text) {
      this.speaker = speaker;
      this.prev = prev;
      this.text = text;
      if (prev != null) {
         prev.next = this;
      }
   }

   public Dialogue next() {
      return this.next;
   }

   public Dialogue setAction(Consumer<ScreenDialogue> c) {
      this.action = c;
      return this;
   }

   public void executeAction(ScreenDialogue screen) {
      if (this.action != null) {
         this.action.accept(screen);
      }
   }
}
