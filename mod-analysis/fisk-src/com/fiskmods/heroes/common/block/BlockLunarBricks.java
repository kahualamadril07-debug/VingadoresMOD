package com.fiskmods.heroes.common.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class BlockLunarBricks extends Block {
   public static final String[] NAMES = new String[]{"default", "polished", "chiseled"};
   public static final String[] TEXTURE_NAMES = new String[]{null, "polished", "chiseled"};
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public BlockLunarBricks() {
      super(Material.field_151576_e);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_149691_a(int side, int metadata) {
      if (metadata < 0 || metadata >= TEXTURE_NAMES.length) {
         metadata = 0;
      }

      return this.icons[metadata];
   }

   public int func_149692_a(int metadata) {
      return metadata;
   }

   @SideOnly(Side.CLIENT)
   public void func_149666_a(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < TEXTURE_NAMES.length; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_149651_a(IIconRegister iconRegister) {
      this.icons = new IIcon[TEXTURE_NAMES.length];

      for (int i = 0; i < this.icons.length; i++) {
         String s = this.func_149641_N();
         if (TEXTURE_NAMES[i] != null) {
            s = s + "_" + TEXTURE_NAMES[i];
         }

         this.icons[i] = iconRegister.func_94245_a(s);
      }
   }
}
