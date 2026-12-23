package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockSuitAugmentor extends Block {
   @SideOnly(Side.CLIENT)
   private IIcon iconTop;
   @SideOnly(Side.CLIENT)
   private IIcon iconBottom;

   public BlockSuitAugmentor() {
      super(Material.field_151573_f);
   }

   public boolean func_149727_a(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
      if (!world.field_72995_K && player.func_82247_a(x, y, z, side, player.func_70694_bm())) {
         player.openGui("fiskheroes", 8, world, x, y, z);
      }

      return true;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : this.field_149761_L);
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.field_149761_L = iconRegister.func_94245_a(this.func_149641_N() + "_side");
      this.iconTop = iconRegister.func_94245_a(this.func_149641_N() + "_top");
      this.iconBottom = iconRegister.func_94245_a(this.func_149641_N() + "_bottom");
   }
}
