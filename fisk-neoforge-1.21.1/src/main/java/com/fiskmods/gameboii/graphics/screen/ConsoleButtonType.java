// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen;

public enum ConsoleButtonType {
   Z(90),
   X(88),
   C(67),
   V(86);

   public final int keyCode;

   ConsoleButtonType(int key) {
      this.keyCode = key;
   }
}
