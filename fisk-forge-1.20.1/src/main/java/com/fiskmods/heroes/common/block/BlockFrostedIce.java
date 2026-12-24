package com.fiskmods.heroes.common.block;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.EnumSkyBlock;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class BlockFrostedIce extends BlockIce {
   private IIcon[] icons = new IIcon[4];

   public BlockFrostedIce() {
   }

   protected boolean canSilkHarvest() {
      return false;
   }

   public void tick(Level world, int x, int y, int z, Random random) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (random.nextInt(3) != 0 && (this.getNeighboringIce(world, x, y, z) >= 4 || world.getSavedLightValue(EnumSkyBlock.Block, x, y, z) <= 11 - metadata)) {
         world.scheduleTick(x, y, z, this, Mth.getRandomIntegerInRange(random, 20, 40));
      } else {
         this.tryMelt(world, x, y, z, random, true);
      }
   }

   public void neighborChanged(Level world, int x, int y, int z, Block block) {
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
         if (world.getBlockState(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
            if (++i >= 4) {
               return i;
            }
         }
      }

      return i;
   }

   protected void tryMelt(Level world, int x, int y, int z, Random random, boolean cascade) {
      int metadata = world.getBlockMetadata(x, y, z);
      if (metadata < 3) {
         world.setBlockMetadataWithNotify(x, y, z, metadata + 1, 2);
         world.scheduleTick(x, y, z, this, Mth.getRandomIntegerInRange(random, 20, 40));
      } else {
         this.meltIntoWater(world, x, y, z);
         if (cascade) {
            for (ForgeDirection dir : ForgeDirection.values()) {
               if (world.getBlockState(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == this) {
                  this.tryMelt(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, random, false);
               }
            }
         }
      }
   }

   protected void meltIntoWater(Level world, int x, int y, int z) {
      if (world.provider.isHellWorld) {
         world.removeBlock(x, y, z);
      } else {
         this.destroy(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
         world.setBlock(x, y, z, Blocks.water);

         for (ForgeDirection dir : ForgeDirection.values()) {
            if (world.getBlockState(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == ModBlocks.iceLayer
               && world.getBlockMetadata(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ) == dir.ordinal()) {
               world.removeBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ);
            }
         }
      }
   }

   public IIcon getIcon(int side, int metadata) {
      return this.icons[Mth.clamp(metadata, 0, this.icons.length - 1)];
   }

   public void registerIcons(IIconRegister iconRegister) {
      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getTextureName() + "_" + i);
      }
   }
}
