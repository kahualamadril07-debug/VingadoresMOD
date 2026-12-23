package com.fiskmods.heroes.client;

public class WingPair {
   public final WingPair.Wing right = new WingPair.Wing();
   public final WingPair.Wing left = new WingPair.Wing();

   public WingPair() {
   }

   public WingPair.Wing get(int index) {
      return index == 0 ? this.right : this.left;
   }

   public static class Wing {
      public float flexY;
      public float flexZ;
      public float rotX;
      public float rotY;
      public float rotZ;

      public Wing() {
      }
   }
}
