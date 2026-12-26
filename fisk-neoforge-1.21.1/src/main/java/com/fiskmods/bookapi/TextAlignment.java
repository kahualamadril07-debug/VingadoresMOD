// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi;

public enum TextAlignment {
   LEFT,
   CENTER,
   RIGHT;

   TextAlignment() {
   }

   public static TextAlignment get(String s) {
      if ("center".equals(s)) {
         return CENTER;
      } else {
         return "right".equals(s) ? RIGHT : LEFT;
      }
   }
}
