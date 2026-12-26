// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen;

import com.fiskmods.gameboii.engine.InputKey;
import com.fiskmods.gameboii.graphics.screen.style.ButtonStyle;
import com.fiskmods.gameboii.graphics.screen.style.TextProvider;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class Slider extends AbstractButton implements TextProvider {
   private final ButtonStyle<Slider> style;
   private final String name;
   private final Supplier<Float> getter;
   private final Consumer<Float> setter;

   public Slider(Screen screen, Rectangle bounds, ButtonStyle<Slider> style, String name, Supplier<Float> get, Consumer<Float> set) {
      super(screen, bounds);
      this.style = style;
      this.name = name;
      this.getter = get;
      this.setter = set;
   }

   public static ButtonFactory factory(ButtonStyle<Slider> style, String name, Supplier<Float> get, Consumer<Float> set) {
      return (screen, bounds) -> new Slider(screen, bounds, style, name, get, set);
   }

   public static Function<ButtonStyle<Slider>, ButtonFactory> factory(String name, Supplier<Float> get, Consumer<Float> set) {
      return style -> (screen, bounds) -> new Slider(screen, bounds, style, name, get, set);
   }

   @Override
   public String getText() {
      return String.format("%s: %d%%", this.name, Math.round(this.getValue() * 100.0F));
   }

   public float getValue() {
      return this.getter.get();
   }

   @Override
   public void keyInput(int keyCode) {
      float incr = InputKey.SHIFT.isPressed() ? 0.01F : 0.1F;
      float f = this.getter.get();
      if (!(f > 0.0F) || keyCode != 37 && keyCode != 65) {
         if (f < 1.0F && (keyCode == 39 || keyCode == 68)) {
            this.setter.accept(Math.min(f + incr, 1.0F));
         }
      } else {
         this.setter.accept(Math.max(f - incr, 0.0F));
      }
   }

   @Override
   public void draw(Graphics2D g2d, boolean selected) {
      this.style.draw(g2d, this.screen, this, selected);
   }
}
