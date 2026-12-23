package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ITileEntityProvider;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.IBlockAccess;
import net.minecraft.world.level.level.Level;

public class BlockIceLayer extends Block implements ITileEntityProvider {
   public BlockIceLayer() {
      super(Material.packedIce);
      this.slipperiness = 0.98F;
   }

   public boolean isOpaqueCube() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderType() {
      return 0;
   }

   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public AABB getCollisionBoundingBoxFromPool(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionBoundingBoxFromPool(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      float f = 0.0625F;
      int i = world.getBlockMetadata(x, y, z);
      TileEntityIceLayer tile = (TileEntityIceLayer)world.getTileEntity(x, y, z);
      if (tile != null) {
         float f1 = tile.thickness / 4.0F;
         if (i == 0) {
            this.setBlockBounds(0.0F, f * (16.0F - f1), 0.0F, 1.0F, 1.0F, 1.0F);
         } else if (i == 1) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, f1 * f, 1.0F);
         } else if (i == 2) {
            this.setBlockBounds(0.0F, 0.0F, f * (16.0F - f1), 1.0F, 1.0F, 1.0F);
         } else if (i == 3) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f1 * f);
         } else if (i == 4) {
            this.setBlockBounds(f * (16.0F - f1), 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         } else if (i == 5) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, f1 * f, 1.0F, 1.0F);
         }
      }

      super.setBlockBoundsBasedOnState(world, x, y, z);
   }

   @SideOnly(Side.CLIENT)
   public boolean shouldSideBeRendered(BlockGetter world, int x, int y, int z, int side) {
      return side == 1 || super.shouldSideBeRendered(world, x, y, z, side);
   }

   public int quantityDropped(Random rand) {
      return 0;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.blockIcon = iconRegister.registerIcon("ice_packed");
   }

   public BlockEntity createNewTileEntity(Level world, int metadata) {
      return new TileEntityIceLayer();
   }
}
