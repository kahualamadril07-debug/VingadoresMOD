package com.fiskmods.heroes.common.data.type;

/** Port fiel de SplitShort (1.7.10): par de bytes (lado esquerdo/direito de arma). */
public enum SplitShort {
   LEFT,
   RIGHT;

   SplitShort() {
   }

   public int get(short s) {
      return s >> 8 - 8 * this.ordinal() & 0xFF;
   }

   public static Number bake(int left, int right) {
      return right & 0xFF | (left & 0xFF) << 8;
   }
}
