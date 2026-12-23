package com.fiskmods.heroes.client.gui.nodes;

public class GuiParticle {
   public final int index;
   private final int maxTimer;
   private int timer;

   public GuiParticle(int i, int max) {
      this.index = i;
      this.maxTimer = max;
   }

   public boolean update() {
      return ++this.timer > this.maxTimer;
   }

   public float getTimer(float partialTicks) {
      return (this.timer + partialTicks - 1.0F) / this.maxTimer;
   }
}
