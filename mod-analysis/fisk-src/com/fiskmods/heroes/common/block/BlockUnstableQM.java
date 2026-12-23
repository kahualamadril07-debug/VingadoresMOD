package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.render.block.RenderBlockUnstableQM;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockUnstableQM extends BlockSH {
   public static int renderPass;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockUnstableQM() {
      super(Material.field_151576_e);
   }

   public int func_149677_c(IBlockAccess world, int x, int y, int z) {
      return renderPass == 0 ? 15728880 : super.func_149677_c(world, x, y, z);
   }

   public int func_149645_b() {
      return RenderBlockUnstableQM.RENDER_ID;
   }

   public int func_149692_a(int metadata) {
      return metadata;
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      return renderPass == 1 ? this.field_149761_L : this.icons[MathHelper.func_76125_a(metadata, 0, this.icons.length - 1)];
   }

   @SideOnly(Side.CLIENT)
   public void func_149666_a(Item item, CreativeTabs tab, List subItems) {
      subItems.add(new ItemStack(item, 1, 0));
      subItems.add(new ItemStack(item, 1, 1));
      subItems.add(new ItemStack(item, 1, 2));
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      super.func_149651_a(iconRegister);
      this.icons = new IIcon[3];

      for (int i = 0; i < this.icons.length; i++) {
         this.icons[i] = iconRegister.func_94245_a(this.func_149641_N() + "_" + i);
      }
   }
}
