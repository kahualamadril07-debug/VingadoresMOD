package com.fiskmods.heroes.common.world.structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import com.fiskmods.heroes.common.compat.WeightedRandomChestContent;
import net.minecraft.world.level.Level;

public abstract class Structure {
   protected final Level worldObj;
   protected int xCoord;
   protected int yCoord;
   protected int zCoord;
   protected boolean simulate = false;
   protected boolean mirrorX;
   protected boolean mirrorZ;
   protected int maxY;
   protected final List<StructurePoint> coverage = new ArrayList<>();

   public Structure(Level world) {
      this.worldObj = world;
   }

   public int getYGen(Random rand, int x, int z) {
      return Math.max(this.worldObj.getTopSolidOrLiquidBlock(x, z), this.worldObj.provider.getAverageGroundLevel());
   }

   public abstract void generate(Random var1);

   public Structure mirror(boolean x, boolean z) {
      this.mirrorX = x;
      this.mirrorZ = z;
      return this;
   }

   public Structure setCenter(int x, int y, int z) {
      this.xCoord = x;
      this.yCoord = y;
      this.zCoord = z;
      return this;
   }

   public void setBlock(int x, int y, int z, Block block, int metadata) {
      if (this.mirrorX && this.mirrorZ) {
         if (x != 0 || z != 0) {
            this.set(this.xCoord + z, this.yCoord + y, this.zCoord - x, block, StructureHelper.mirrorX(block, StructureHelper.rotate(block, metadata)));
            this.set(this.xCoord - z, this.yCoord + y, this.zCoord + x, block, StructureHelper.mirrorZ(block, StructureHelper.rotate(block, metadata)));
            this.set(this.xCoord - x, this.yCoord + y, this.zCoord - z, block, StructureHelper.mirrorXZ(block, metadata));
         }
      } else {
         if (this.mirrorX && x != 0) {
            this.set(this.xCoord - x, this.yCoord + y, this.zCoord + z, block, StructureHelper.mirrorX(block, metadata));
         }

         if (this.mirrorZ && z != 0) {
            this.set(this.xCoord + x, this.yCoord + y, this.zCoord - z, block, StructureHelper.mirrorZ(block, metadata));
         }
      }

      this.set(this.xCoord + x, this.yCoord + y, this.zCoord + z, block, metadata);
   }

   private void set(int x, int y, int z, Block block, int metadata) {
      Block block1 = null;
      if (this.simulate
         || ((block1 = this.worldObj.getBlock(x, y, z)) != block || this.worldObj.getBlockMetadata(x, y, z) != metadata)
            && block1.getBlockHardness(this.worldObj, x, y, z) != -1.0F) {
         if (this.simulate) {
            this.maxY = Math.max(this.maxY, y);
            StructurePoint p = new StructurePoint(x, y, z);
            if (this.coverage.contains(p)) {
               this.coverage.stream().filter(p::equals).forEach(p1 -> p1.posY = Math.min(p1.posY, y));
            } else {
               this.coverage.add(p);
            }
         } else {
            this.placeBlock(x, y, z, block, metadata, 2);
         }
      }
   }

   public void placeBlock(int x, int y, int z, Block block, int metadata, int flags) {
      this.worldObj.setBlock(x, y, z, block, metadata, flags);
   }

   protected boolean generateStructureChestContents(Random random, int x, int y, int z, WeightedRandomChestContent[] chestContent, int itemsToGenerate) {
      int i = this.xCoord + x;
      int j = this.yCoord + y;
      int k = this.zCoord + z;
      if (this.worldObj.getBlock(i, j, k) != Blocks.chest) {
         this.worldObj.setBlock(i, j, k, Blocks.chest, 0, 2);
         TileEntityChest tile = (TileEntityChest)this.worldObj.getTileEntity(i, j, k);
         if (tile != null) {
            WeightedRandomChestContent.generateChestContents(random, chestContent, tile, itemsToGenerate);
         }

         return true;
      } else {
         return false;
      }
   }

   protected boolean fillStructureInventory(Block block, Random random, int x, int y, int z, WeightedRandomChestContent[] chestContent, int itemsToGenerate) {
      int i = this.xCoord + x;
      int j = this.yCoord + y;
      int k = this.zCoord + z;
      if (this.worldObj.getBlock(i, j, k) == block) {
         Container inventory = (Container)this.worldObj.getTileEntity(i, j, k);
         if (inventory != null) {
            WeightedRandomChestContent.generateChestContents(random, chestContent, inventory, itemsToGenerate);
         }

         return true;
      } else {
         return false;
      }
   }
}
