package com.fiskmods.heroes.common.compat;

/** Port fiel da classe DestroyBlockProgress (net.minecraft.client.renderer, 1.7.10). */
public class DestroyBlockProgress {
   private final int miningPlayerEntId;
   private final net.minecraft.core.BlockPos position;
   private int partiallyDestroyedBlockProgress;
   private int createdAtGuiTicks;

   public DestroyBlockProgress(int entityId, net.minecraft.core.BlockPos pos) {
      this.miningPlayerEntId = entityId;
      this.position = pos;
   }

   public net.minecraft.core.BlockPos getPos() {
      return this.position;
   }

   public void setPartialBlockDamage(int damage) {
      this.partiallyDestroyedBlockProgress = damage;
   }

   public int getPartialBlockDamage() {
      return this.partiallyDestroyedBlockProgress;
   }

   public void setCreatedAtGuiTicks(int ticks) {
      this.createdAtGuiTicks = ticks;
   }

   public int getCreatedAtGuiTicks() {
      return this.createdAtGuiTicks;
   }

   public int getMiningPlayerEntId() {
      return this.miningPlayerEntId;
   }
}
