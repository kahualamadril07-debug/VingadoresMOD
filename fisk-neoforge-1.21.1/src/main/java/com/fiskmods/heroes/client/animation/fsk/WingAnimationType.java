package com.fiskmods.heroes.client.animation.fsk;

/**
 * Port fiel de WingAnimationType (1.7.10): variaveis left_/right_ de asa
 * (flexY/flexZ/rotX/rotY/rotZ) viram setters no WingPair correspondente.
 */

import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.client.WingPair;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WingAnimationType implements AnimationType<WingPair> {
   private static final Pattern PATTERN = Pattern.compile("(right|left)_(.+)");

   public WingAnimationType() {
   }

   public void setup(WingPair setup, Var var, List<Consumer<WingPair>> getters, List<Consumer<WingPair>> setters) {
      Matcher m = PATTERN.matcher(var.name);
      if (m.matches()) {
         BiConsumer<WingPair.Wing, Double> func = this.setup(m.group(2));
         if (func != null) {
            boolean flag = "right".equals(m.group(1));
            setters.add(t -> func.accept(flag ? t.right : t.left, var.getAsDouble()));
         }
      }
   }

   private BiConsumer<WingPair.Wing, Double> setup(String s) {
      switch (s) {
         case "flexY":
            return (w, d) -> w.flexY = d.floatValue();
         case "flexZ":
            return (w, d) -> w.flexZ = d.floatValue();
         case "rotX":
            return (w, d) -> w.rotX = d.floatValue();
         case "rotY":
            return (w, d) -> w.rotY = d.floatValue();
         case "rotZ":
            return (w, d) -> w.rotZ = d.floatValue();
         default:
            return null;
      }
   }
}
