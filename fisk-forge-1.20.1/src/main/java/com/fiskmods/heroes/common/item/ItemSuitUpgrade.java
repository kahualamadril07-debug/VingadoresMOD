package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;

public class ItemSuitUpgrade extends Item implements IItemListEntry {
   private static final int LEVELS = 5;
   @SideOnly(Side.CLIENT)
   public static IIcon outlineIcon;
   @SideOnly(Side.CLIENT)
   private IIcon[] icons;

   public ItemSuitUpgrade() {
      this.setHasSubtypes(true);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int metadata) {
      int i = Mth.clamp_int(metadata, 0, this.icons.length - 1);
      return this.icons[i];
   }

   public String getUnlocalizedName(ItemStack stack) {
      int i = Mth.clamp_int(stack.getMetadata(), 0, 4);
      return super.getUnlocalizedName() + "_" + i;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      for (int i = 0; i < 5; i++) {
         list.add(new ItemStack(item, 1, i));
      }
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[5];
      outlineIcon = iconRegister.registerIcon(this.getIconString() + "_outline");

      for (int i = 0; i < 5; i++) {
         this.icons[i] = iconRegister.registerIcon(this.getIconString() + "_" + i);
      }
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getUnlocalizedName();
   }
}
