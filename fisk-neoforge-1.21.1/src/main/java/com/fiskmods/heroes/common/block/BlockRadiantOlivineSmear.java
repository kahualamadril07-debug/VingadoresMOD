package com.fiskmods.heroes.common.block;

/** Port fiel de BlockRadiantOlivineSmear (1.7.10): planta luminosa (luz 0.75 fiel). */
public class BlockRadiantOlivineSmear extends net.minecraft.world.level.block.Block {
   private int dropAmount = 1;

   public BlockRadiantOlivineSmear() {
      super(Material.props(Material.plants, -1.0F, -1.0F, 0.75F, null).noCollission().noOcclusion());
   }

   public int getDropAmount() {
      return this.dropAmount;
   }
}
