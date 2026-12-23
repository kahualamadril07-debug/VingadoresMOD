package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class BlockDwarfStar extends BlockRotatedPillar {
   public BlockDwarfStar() {
      super(Material.field_151573_f);
      this.func_149672_a(Block.field_149777_j);
      this.setHarvestLevel("pickaxe", 3);
      this.func_149711_c(17.5F);
      this.func_149752_b(4000.0F);
   }

   public boolean isBeaconBase(IBlockAccess world, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   protected IIcon func_150163_b(int side) {
      return this.field_149761_L;
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_150164_N = iconRegister.func_94245_a(this.func_149641_N() + "_top");
      this.field_149761_L = iconRegister.func_94245_a(this.func_149641_N());
   }
}
