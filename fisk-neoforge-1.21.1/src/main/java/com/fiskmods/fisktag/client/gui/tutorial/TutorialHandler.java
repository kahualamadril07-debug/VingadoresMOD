package com.fiskmods.fisktag.client.gui.tutorial;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;

/** Port fiel de TutorialHandler (fisktag 1.7.10): fila/ativação dos passos do tutorial. */
public class TutorialHandler {
   private final List<TutorialElement> remaining = new ArrayList<>();
   private final List<TutorialElement> activeElements = new ArrayList<>();
   private final Set<String> completed = new HashSet<>();
   private TutorialElement topElement;
   private int idleTime;
   private final Consumer<TutorialHandler> saveCallback;

   public TutorialHandler(Consumer<TutorialHandler> saveCallback) {
      this.saveCallback = saveCallback;
   }

   public TutorialHandler register(String id, TutorialElement element) {
      element.id = id;
      this.remaining.add(element);
      return this;
   }

   public void render(GuiGraphics graphics, int width, int height, float partialTicks) {
      this.activeElements.forEach(t -> t.render(graphics, width, height, partialTicks));
   }

   public void tick() {
      this.activeElements.removeIf(TutorialElement::tick);
      if (this.topElement != null) {
         if (this.topElement.id != null && !this.topElement.shouldTrigger(this)) {
            this.remaining.add(0, this.topElement);
            this.idleTime = this.topElement.closeTimeout;
            this.topElement.close();
            this.topElement = null;
         } else if (this.topElement.isClosed()) {
            this.idleTime = this.topElement.closeTimeout;
            if (this.topElement.id != null) {
               this.completed.add(this.topElement.id);
               this.saveCallback.accept(this);
            }

            if (this.topElement.child != null) {
               this.activeElements.add(this.topElement = this.topElement.child);
            } else {
               this.topElement = null;
            }
         }
      }

      if (this.idleTime > 0) {
         this.idleTime--;
      } else {
         if (!this.remaining.isEmpty() && this.topElement == null) {
            Iterator<TutorialElement> iter = this.remaining.iterator();

            while (iter.hasNext()) {
               TutorialElement e;
               if ((e = iter.next()).shouldTrigger(this)) {
                  this.activeElements.add(this.topElement = e);
                  this.topElement.closed = false;
                  iter.remove();
                  break;
               }
            }
         }
      }
   }

   public boolean isEmpty() {
      return this.activeElements.isEmpty();
   }

   public <T extends TutorialElement> Optional<T> get(Class<T> type) {
      return type.isInstance(this.topElement) ? Optional.of(type.cast(this.topElement)) : Optional.empty();
   }

   public String[] save() {
      return this.completed.toArray(new String[0]);
   }

   public void load(String[] ids) {
      this.completed.addAll(Arrays.asList(ids));
      this.remaining.removeIf(t -> this.completed.contains(t.id));
   }
}
