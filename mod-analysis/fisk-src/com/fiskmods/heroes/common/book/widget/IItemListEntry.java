package com.fiskmods.heroes.common.book.widget;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public interface IItemListEntry {
   void getListItems(Item var1, CreativeTabs var2, List var3);

   String getPageLink(ItemStack var1);
}
