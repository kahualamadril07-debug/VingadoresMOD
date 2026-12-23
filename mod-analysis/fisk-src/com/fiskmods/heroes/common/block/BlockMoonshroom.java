package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.world.gen.feature.WorldGenBigMoonshroom;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockMoonshroom extends BlockBush implements IGrowable {
   private Random rand = new Random();
   private IIcon[] icons;

   public BlockMoonshroom() {
      this.func_149675_a(true);
   }

   public boolean grow(World world, int x, int y, int z, Random rand) {
      int metadata = world.func_72805_g(x, y, z);
      world.func_147468_f(x, y, z);
      if (new WorldGenBigMoonshroom().func_76484_a(world, rand, x, y, z)) {
         return true;
      }

      world.func_147465_d(x, y, z, this, metadata, 3);
      return false;
   }

   public boolean func_149851_a(World world, int x, int y, int z, boolean flag) {
      return true;
   }

   public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
      return rand.nextFloat() < 0.4;
   }

   public void func_149853_b(World world, Random rand, int x, int y, int z) {
      this.grow(world, x, y, z, rand);
   }

   public void func_149719_a(IBlockAccess world, int x, int y, int z) {
      int i = world.func_72805_g(x, y, z);
      float f = 0.0625F;
      float f1 = f * 4.0F;
      this.func_149676_a(f1, 0.0F, f1, 1.0F - f1, (5 + i) * f, 1.0F - f1);
   }

   public void func_149674_a(World world, int x, int y, int z, Random rand) {
      if (rand.nextInt(15) == 0) {
         byte r = 4;
         int maxGroupSize = 5;

         for (int x1 = x - r; x1 <= x + r; x1++) {
            for (int y1 = z - r; y1 <= z + r; y1++) {
               for (int z1 = y - 1; z1 <= y + 1; z1++) {
                  if (world.func_147439_a(x1, z1, y1) == this) {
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
            if (world.func_147437_c(var12, y1, z1) && this.func_149718_j(world, var12, y1, z1)) {
               x = var12;
               y = y1;
               z = z1;
            }

            var12 = x + rand.nextInt(3) - 1;
            y1 = y + rand.nextInt(2) - rand.nextInt(2);
            z1 = z + rand.nextInt(3) - 1;
         }

         if (world.func_147437_c(var12, y1, z1) && this.func_149718_j(world, var12, y1, z1)) {
            world.func_147465_d(var12, y1, z1, this, rand.nextInt(5), 2);
         }
      }
   }

   public boolean func_149742_c(World world, int x, int y, int z) {
      return super.func_149742_c(world, x, y, z) && this.func_149718_j(world, x, y, z);
   }

   protected boolean func_149854_a(Block block) {
      return block.func_149730_j();
   }

   public boolean func_149718_j(World world, int x, int y, int z) {
      if (y >= 0 && y < 256) {
         Block block = world.func_147439_a(x, y - 1, z);
         return block == ModBlocks.lunarSoil || block == ModBlocks.compactedLunarSoil || block == ModBlocks.lunarRock;
      } else {
         return false;
      }
   }

   public int func_149660_a(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int metadata) {
      return this.rand.nextInt(5);
   }

   public IIcon func_149691_a(int side, int metadata) {
      return side == 1 ? this.icons[2] : this.icons[metadata % this.icons.length];
   }

   public void func_149651_a(IIconRegister iconRegister) {
      this.icons = new IIcon[5];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_" + i);
      }
   }
}
