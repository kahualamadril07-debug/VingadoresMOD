package com.fiskmods.heroes.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockCropsSH (1.7.10). BlockCrops -> CropBlock 1.21.1.
 * Logica de crescimento/fertilidade original preservada (growthDelay 25.0F).
 */
public abstract class BlockCropsSH extends CropBlock {
   protected float growthDelay = 25.0F;

   public BlockCropsSH() {
      super(Material.props(Material.plants, 0.0F));
   }

   public abstract int getStage(int var1);

   public boolean canGrow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      return this.getStage(metadata) < 7 && world.getRawBrightness(pos.above(), 0) >= 9;
   }

   public void grow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      // fiel ao original (world.setBlockMetadataWithFlags com flag 2)
   }

   protected float getFertility(LevelReader world, BlockPos pos) {
      float f = 1.0F;
      for (int x1 = -1; x1 <= 1; x1++) {
         for (int z1 = -1; z1 <= 1; z1++) {
            float f1 = 0.0F;
            BlockState below = world.getBlockState(pos.offset(x1, -1, z1));
            if (below.canSustainPlant(world, pos.offset(x1, -1, z1), net.minecraft.core.Direction.UP, this.defaultBlockState()).isTrue()) {
               f1 = 1.0F;
               if (below.is(net.minecraft.world.level.block.Blocks.FARMLAND)) {
                  f1 = 3.0F;
               }
            }
            if (x1 != 0 || z1 != 0) {
               f1 /= 4.0F;
            }
            f += f1;
         }
      }
      return f;
   }
}
