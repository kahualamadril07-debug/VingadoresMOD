package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.world.gen.feature.WorldGenBigMoonshroom;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.BonemealableBlock;
import com.fiskmods.heroes.common.compat.IIconRegister;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockMoonshroom extends BlockBush implements IGrowable {
   private Random rand = new Random();
   private IIcon[] icons;

   public BlockMoonshroom() {
      this.setTickRandomly(true);
   }

   public boolean grow(Level world, int x, int y, int z, Random rand) {
      int metadata = world.getBlockMetadata(x, y, z);
      world.setBlockToAir(x, y, z);
      if (new WorldGenBigMoonshroom().generate(world, rand, x, y, z)) {
         return true;
      }

      world.setBlock(x, y, z, this, metadata, 3);
      return false;
   }

   public boolean canFertilize(Level world, int x, int y, int z, boolean flag) {
      return true;
   }

   public boolean shouldFertilize(Level world, Random rand, int x, int y, int z) {
      return rand.nextFloat() < 0.4;
   }

   public void fertilize(Level world, Random rand, int x, int y, int z) {
      this.grow(world, x, y, z, rand);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      int i = world.getBlockMetadata(x, y, z);
      float f = 0.0625F;
      float f1 = f * 4.0F;
      this.setBlockBounds(f1, 0.0F, f1, 1.0F - f1, (5 + i) * f, 1.0F - f1);
   }

   public void updateTick(Level world, int x, int y, int z, Random rand) {
      if (rand.nextInt(15) == 0) {
         byte r = 4;
         int maxGroupSize = 5;

         for (int x1 = x - r; x1 <= x + r; x1++) {
            for (int y1 = z - r; y1 <= z + r; y1++) {
               for (int z1 = y - 1; z1 <= y + 1; z1++) {
                  if (world.getBlock(x1, z1, y1) == this) {
                     if (--maxGroupSize <= 0) {
                        return;
                     }
                  }
               }
            }
         }

         int var12 = x + rand.nextInt(3) - 1;
         int y1 = y + rand.nextInt(2) - rand.nextInt(2);
         int z1 = z + rand.nextInt(3) - 1;

         for (int i = 0; i < 4; i++) {
            if (world.isAirBlock(var12, y1, z1) && this.canBlockStay(world, var12, y1, z1)) {
               x = var12;
               y = y1;
               z = z1;
            }

            var12 = x + rand.nextInt(3) - 1;
            y1 = y + rand.nextInt(2) - rand.nextInt(2);
            z1 = z + rand.nextInt(3) - 1;
         }

         if (world.isAirBlock(var12, y1, z1) && this.canBlockStay(world, var12, y1, z1)) {
            world.setBlock(var12, y1, z1, this, rand.nextInt(5), 2);
         }
      }
   }

   public boolean canPlaceBlockAt(Level world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return block.isFullBlock();
   }

   public boolean canBlockStay(Level world, int x, int y, int z) {
      if (y >= 0 && y < 256) {
         Block block = world.getBlock(x, y - 1, z);
         return block == ModBlocks.lunarSoil || block == ModBlocks.compactedLunarSoil || block == ModBlocks.lunarRock;
      } else {
         return false;
      }
   }

   public int onBlockPlaced(Level world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata) {
      return this.rand.nextInt(5);
   }

   public IIcon getIcon(int side, int metadata) {
      return side == 1 ? this.icons[2] : this.icons[metadata % this.icons.length];
   }

   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[5];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getTextureName() + "_" + i);
      }
   }
}
