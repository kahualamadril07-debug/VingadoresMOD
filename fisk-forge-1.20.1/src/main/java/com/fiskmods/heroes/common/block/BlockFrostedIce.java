package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockIce;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.LightLayer;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class BlockFrostedIce extends BlockIce {
   private IIcon[] icons = new IIcon[4];

   public BlockFrostedIce() {
   }

   protected boolean canSilkHarvest() {
      return false;
   }

   public void updateTick(Level world, int x, int y, int z, Random rand) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (rand.nextInt(3) != 0 && (this.getNeighboringIce(world, x, y, z) >= 4 || world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) <= 11 - metadata)) {
         world.scheduleBlockUpdate(x, y, z, this, Mth.getRandomIntegerInRange(rand, 20, 40));
      } else {
         this.tryMelt(world, x, y, z, rand, true);
      }
   }

   public void onNeighborBlockChange(Level world, int x, int y, int z, Block block) {
      if (block == this) {
         int i = this.getNeighboringIce(world, x, y, z);
         if (i < 2) {
            this.meltIntoWater(world, x, y, z);
         }
      }
   }

   public int getNeighboringIce(Level world, int x, int y, int z) {
      int i = 0;

      for (ForgeDirection dir : ForgeDirection.values()) {
         if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
            if (++i >= 4) {
               return i;
            }
         }
      }

      return i;
   }

   protected void tryMelt(Level world, int x, int y, int z, Random rand, boolean cascade) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata < 3) {
         world.setBlockMetadataWithNotify(x, y, z, metadata + 1, 2);
         world.scheduleBlockUpdate(x, y, z, this, Mth.getRandomIntegerInRange(rand, 20, 40));
      } else {
         this.meltIntoWater(world, x, y, z);
         if (cascade) {
            for (ForgeDirection dir : ForgeDirection.values()) {
               if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
                  this.tryMelt(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, rand, false);
               }
            }
         }
      }
   }

   protected void meltIntoWater(Level world, int x, int y, int z) {
      if (world.provider.isHellWorld) {
         world.setBlockToAir(x, y, z);
      } else {
         this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, Blocks.water);

         for (ForgeDirection dir : ForgeDirection.values()) {
            if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == ModBlocks.iceLayer
               && world.getBlockMetadata(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == dir.ordinal()) {
               world.setBlockToAir(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
            }
         }
      }
   }

   public IIcon getIcon(int side, int metadata) {
      return this.icons[Mth.clamp_int(metadata, 0, this.icons.length - 1)];
   }

   public void registerIcons(IIconRegister iconRegister) {
      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getTextureName() + "_" + i);
      }
   }
}
