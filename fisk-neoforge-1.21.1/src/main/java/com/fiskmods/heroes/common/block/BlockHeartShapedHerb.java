package com.fiskmods.heroes.common.block;

/** Port fiel de BlockHeartShapedHerb (1.7.10): growthDelay 60.0F fiel. */
public class BlockHeartShapedHerb extends BlockCropsSH {
   public static int renderPass;

   public BlockHeartShapedHerb() {
      this.growthDelay = 60.0F;
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }
}
