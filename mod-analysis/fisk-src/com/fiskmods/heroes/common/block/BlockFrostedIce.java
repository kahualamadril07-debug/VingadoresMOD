package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockFrostedIce extends BlockIce {
   private IIcon[] icons = new IIcon[4];

   public BlockFrostedIce() {
   }

   protected boolean func_149700_E() {
      return false;
   }

   public void func_149674_a(World world, int x, int y, int z, Random rand) {
      int metadata = world.func_72805_g(x, y, z);
      if (rand.nextInt(3) != 0 && (this.getNeighboringIce(world, x, y, z) >= 4 || world.func_72972_b(EnumSkyBlock.Block, x, y, z) <= 11 - metadata)) {
         world.func_147464_a(x, y, z, this, MathHelper.func_76136_a(rand, 20, 40));
      } else {
         this.tryMelt(world, x, y, z, rand, true);
      }
   }

   public void func_149695_a(World world, int x, int y, int z, Block block) {
      if (block == this) {
         int i = this.getNeighboringIce(world, x, y, z);
         if (i < 2) {
            this.meltIntoWater(world, x, y, z);
         }
      }
   }

   public int getNeighboringIce(World world, int x, int y, int z) {
      int i = 0;

      for (ForgeDirection dir : ForgeDirection.values()) {
         if (world.func_147439_a(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
            if (++i >= 4) {
               return i;
            }
         }
      }

      return i;
   }

   protected void tryMelt(World world, int x, int y, int z, Random rand, boolean cascade) {
      int metadata = world.func_72805_g(x, y, z);
      if (metadata < 3) {
         world.func_72921_c(x, y, z, metadata + 1, 2);
         world.func_147464_a(x, y, z, this, MathHelper.func_76136_a(rand, 20, 40));
      } else {
         this.meltIntoWater(world, x, y, z);
         if (cascade) {
            for (ForgeDirection dir : ForgeDirection.values()) {
               if (world.func_147439_a(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
                  this.tryMelt(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, rand, false);
               }
            }
         }
      }
   }

   protected void meltIntoWater(World world, int x, int y, int z) {
      if (world.field_73011_w.field_76575_d) {
         world.func_147468_f(x, y, z);
      } else {
         this.func_149697_b(world, x, y, z, world.func_72805_g(x, y, z), 0);
         world.func_147449_b(x, y, z, Blocks.field_150355_j);

         for (ForgeDirection dir : ForgeDirection.values()) {
            if (world.func_147439_a(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == ModBlocks.iceLayer
               && world.func_72805_g(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == dir.ordinal()) {
               world.func_147468_f(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
            }
         }
      }
   }

   public IIcon func_149691_a(int side, int metadata) {
      return this.icons[MathHelper.func_76125_a(metadata, 0, this.icons.length - 1)];
   }

   public void func_149651_a(IIconRegister iconRegister) {
      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_" + i);
      }
   }
}
