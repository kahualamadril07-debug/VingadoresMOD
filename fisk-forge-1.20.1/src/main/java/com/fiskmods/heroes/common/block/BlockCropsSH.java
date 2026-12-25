package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.block.BlockCrops;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.EnumPlantType;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public abstract class BlockCropsSH extends BlockCrops {
   protected float growthDelay = 25.0F;

   public BlockCropsSH() {
   }

   public abstract int getStage(int var1);

   public boolean canGrow(Level world, int x, int y, int z, int metadata, Random random) {
      return this.getStage(metadata) < 7 && world.getBlockLightValue(x, y + 1, z) >= 9;
   }

   public void grow(Level world, int x, int y, int z, int metadata, Random random) {
      world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
   }

   public void tick(Level world, int x, int y, int z, Random random) {
      this.checkAndDropBlock(world, x, y, z);
      int metadata = world.getBlockMetadata(x, y, z);
      if (this.canGrow(world, x, y, z, metadata, random)) {
         float f = this.getFertility(world, x, y, z);
         if (random.nextInt((int)(this.growthDelay / f) + 1) == 0) {
            this.grow(world, x, y, z, metadata, random);
         }
      }
   }

   protected float getFertility(Level world, int x, int y, int z) {
      Block block = world.getBlockState(x, y, z - 1);
      Block block1 = world.getBlockState(x, y, z + 1);
      Block block2 = world.getBlockState(x - 1, y, z);
      Block block3 = world.getBlockState(x + 1, y, z);
      Block block4 = world.getBlockState(x - 1, y, z - 1);
      Block block5 = world.getBlockState(x + 1, y, z - 1);
      Block block6 = world.getBlockState(x + 1, y, z + 1);
      Block block7 = world.getBlockState(x - 1, y, z + 1);
      boolean flag = block2 == this || block3 == this;
      boolean flag1 = block == this || block1 == this;
      boolean flag2 = block4 == this || block5 == this || block6 == this || block7 == this;
      float f = 1.0F;

      for (int x1 = x - 1; x1 <= x + 1; x1++) {
         for (int z1 = z - 1; z1 <= z + 1; z1++) {
            float f1 = 0.0F;
            if (world.getBlockState(x1, y - 1, z1).canSustainPlant(world, x1, y - 1, z1, ForgeDirection.UP, this)) {
               f1 = 1.0F;
               if (world.getBlockState(x1, y - 1, z1).isFertile(world, x1, y - 1, z1)) {
                  f1 = 3.0F;
               }
            }

            if (x1 != x || z1 != z) {
               f1 /= 4.0F;
            }

            f += f1;
         }
      }

      if (flag2 || flag && flag1) {
         f /= 2.0F;
      }

      return f;
   }

   public EnumPlantType getPlantType(BlockGetter world, int x, int y, int z) {
      return EnumPlantType.Crop;
   }
}
