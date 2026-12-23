package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

public class BlockIceLayer extends Block implements EntityBlock {
   public BlockIceLayer() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.packedIce));
      this.slipperiness = 0.98F;
   }

   public boolean canOcclude() {
      return false;
   }

   public boolean renderAsNormalBlock() {
      return false;
   }

   public int getRenderShape() {
      return 0;
   }

   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public AABB getCollisionShape(Level world, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(world, x, y, z);
      return super.getCollisionShape(world, x, y, z);
   }

   public void setBlockBoundsBasedOnState(BlockGetter world, int x, int y, int z) {
      float f = 0.0625F;
      int i = world.getBlockMetadata(x, y, z);
      TileEntityIceLayer tile = (TileEntityIceLayer)world.getBlockEntity(x, y, z);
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
   public boolean skipRendering(BlockGetter world, int x, int y, int z, int side) {
      return side == 1 || super.skipRendering(world, x, y, z, side);
   }

   public int quantityDropped(Random random) {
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
