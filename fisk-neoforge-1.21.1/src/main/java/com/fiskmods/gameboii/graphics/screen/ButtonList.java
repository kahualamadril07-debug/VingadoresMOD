// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen;

import com.fiskmods.gameboii.graphics.screen.style.ButtonStyle;
import com.fiskmods.gameboii.graphics.screen.style.Centering;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ButtonList {
   private final List<AbstractButton> list = new ArrayList<>();
   private final Screen parent;
   private int selectedId;

   public ButtonList(Screen parent) {
      this.parent = parent;
   }

   public void clear() {
      this.list.clear();
      this.selectedId = 0;
   }

   public void add(AbstractButton button) {
      button.id = this.list.size();
      this.list.add(button);
   }

   public ButtonList.Builder builder() {
      return new ButtonList.Builder();
   }

   public int getSelectedId() {
      return this.selectedId;
   }

   public void cycle(int offset) {
      this.selectedId += offset;
      int size = this.list.size();

      while (this.selectedId < 0) {
         this.selectedId += size;
      }

      while (this.selectedId >= size) {
         this.selectedId -= size;
      }
   }

   public void press() {
      if (this.selectedId >= 0 && this.selectedId < this.list.size()) {
         this.list.get(this.selectedId).onPressed();
         this.parent.playButtonPressSound();
      }
   }

   public void keyTyped(int keyCode) {
      if (!this.list.isEmpty()) {
         if (keyCode == 40 || keyCode == 83) {
            this.cycle(1);
            return;
         }

         if (keyCode == 38 || keyCode == 87) {
            this.cycle(-1);
            return;
         }

         if (keyCode == 10 || keyCode == 32) {
            this.press();
            return;
         }

         if (this.selectedId >= 0 && this.selectedId < this.list.size()) {
            this.list.get(this.selectedId).keyInput(keyCode);
         }
      }
   }

   public void draw(Graphics2D g2d) {
      this.list.forEach(t -> t.draw(g2d, t.id == this.selectedId));
   }

   public class Builder {
      private final List<ButtonFactory> buttons = new ArrayList<>();
      private ButtonLayout layout = ButtonLayout.IDENTITY;
      private Centering centering = Centering.NONE;

      public Builder() {
      }

      public ButtonList.Builder button(ButtonFactory factory) {
         this.buttons.add(factory);
         return this;
      }

      public <T extends AbstractButton> ButtonList.Builder add(Class<T> type, Function<ButtonStyle<T>, ButtonFactory> factoryFunction) {
         this.buttons.add(factoryFunction.apply(ButtonList.this.parent.style.getStyle(type)));
         return this;
      }

      public ButtonList.Builder button(String text, Runnable onPressed) {
         return this.add(Button.class, Button.factory(text, onPressed));
      }

      public ButtonList.Builder slider(String name, Supplier<Float> get, Consumer<Float> set) {
         return this.add(Slider.class, Slider.factory(name, get, set));
      }

      public ButtonList.Builder layout(ButtonLayout layout) {
         this.layout = layout;
         return this;
      }

      public ButtonList.Builder center(Centering centering) {
         this.centering = centering;
         return this;
      }

      public void build(int x, int y, int width, int height) {
         Dimension dim = new Dimension(width, height);
         Point root = this.centering.apply(new Point(x, y), dim);

         for (int i = 0; i < this.buttons.size(); i++) {
            Point p = this.layout.transform(root, i, this.buttons.size() - 1);
            ButtonList.this.add(this.buttons.get(i).create(ButtonList.this.parent, new Rectangle(p, dim)));
         }
      }
   }
}
