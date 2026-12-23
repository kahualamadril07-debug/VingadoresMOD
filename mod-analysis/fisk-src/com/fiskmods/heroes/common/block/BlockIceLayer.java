package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockIceLayer extends Block implements ITileEntityProvider {
   public BlockIceLayer() {
      super(Material.field_151598_x);
      this.field_149765_K = 0.98F;
   }

   public boolean func_149662_c() {
      return false;
   }

   public boolean func_149686_d() {
      return false;
   }

   public int func_149645_b() {
      return 0;
   }

   public void func_149683_g() {
      this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
   }

   public AxisAlignedBB func_149668_a(World world, int x, int y, int z) {
      this.func_149719_a(world, x, y, z);
      return super.func_149668_a(world, x, y, z);
   }

   public void func_149719_a(IBlockAccess world, int x, int y, int z) {
      float f = 0.0625F;
      int i = world.func_72805_g(x, y, z);
      TileEntityIceLayer tile = (TileEntityIceLayer)world.func_147438_o(x, y, z);
      if (tile != null) {
         float f1 = tile.thickness / 4.0F;
         if (i == 0) {
            this.func_149676_a(0.0F, f * (16.0F - f1), 0.0F, 1.0F, 1.0F, 1.0F);
         } else if (i == 1) {
            this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, f1 * f, 1.0F);
         } else if (i == 2) {
            this.func_149676_a(0.0F, 0.0F, f * (16.0F - f1), 1.0F, 1.0F, 1.0F);
         } else if (i == 3) {
            this.func_149676_a(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f1 * f);
         } else if (i == 4) {
            this.func_149676_a(f * (16.0F - f1), 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         } else if (i == 5) {
            this.func_149676_a(0.0F, 0.0F, 0.0F, f1 * f, 1.0F, 1.0F);
         }
      }

      super.func_149719_a(world, x, y, z);
   }

   @SideOnly(Side.CLIENT)
   public boolean func_149646_a(IBlockAccess world, int x, int y, int z, int side) {
      return side == 1 || super.func_149646_a(world, x, y, z, side);
   }

   public int func_149745_a(Random rand) {
      return 0;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a("ice_packed");
   }

   public TileEntity func_149915_a(World world, int metadata) {
      return new TileEntityIceLayer();
   }
}
