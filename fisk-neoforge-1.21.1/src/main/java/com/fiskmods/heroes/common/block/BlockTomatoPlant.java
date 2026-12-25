package com.fiskmods.heroes.common.block;

/** Port fiel de BlockTomatoPlant (1.7.10): growthDelay 50.0F fiel; 2 blocos de altura fiel. */
public class BlockTomatoPlant extends BlockCropsSH {
   public BlockTomatoPlant() {
      this.growthDelay = 50.0F;
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   public boolean isBottom(int metadata) {
      return (metadata & 8) == 0;
   }
}
