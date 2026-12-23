package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

public class ItemSuitUpgrade extends Item implements IItemListEntry {
   private static final int LEVELS = 5;
   @SideOnly(Side.CLIENT)
   public static IIcon outlineIcon;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public ItemSuitUpgrade() {
      this.func_77627_a(true);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int metadata) {
      int i = MathHelper.func_76125_a(metadata, 0, this.icons.length - 1);
      return this.icons[i];
   }

   public String func_77667_c(ItemStack stack) {
      int i = MathHelper.func_76125_a(stack.func_77960_j(), 0, 4);
      return super.func_77658_a() + "_" + i;
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      for (int i = 0; i < 5; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      this.icons = new IIcon[5];
      outlineIcon = iconRegister.func_94245_a(this.func_111208_A() + "_outline");

      for (int i = 0; i < 5; i++) {
         this.icons[i] = iconRegister.func_94245_a(this.func_111208_A() + "_" + i);
      }
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.func_77977_a();
   }
}
