// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

import java.util.ArrayList;
import java.util.List;

public class InputKey {
   public static final List<InputKey> KEYS = new ArrayList<>();
   public static final InputKey UP = new InputKey(38, 87);
   public static final InputKey DOWN = new InputKey(40, 83);
   public static final InputKey LEFT = new InputKey(37, 65);
   public static final InputKey RIGHT = new InputKey(39, 68);
   public static final InputKey SHIFT = new InputKey(16);
   public static final InputKey Z = new InputKey(90);
   public static final InputKey X = new InputKey(88);
   public static final InputKey C = new InputKey(67);
   public static final InputKey V = new InputKey(86);
   public final int[] keys;
   private boolean pressed;

   public InputKey(int... keyCodes) {
      this.keys = keyCodes;
      KEYS.add(this);
   }

   public boolean isPressed() {
      return this.pressed;
   }

   public void setPressed(boolean pressed) {
      this.pressed = pressed;
   }
}
