package com.fiskmods.heroes.common.book.widget;

import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public interface IItemListEntry {
   void getListItems(Item var1, CreativeModeTab var2, List var3);

   String getPageLink(ItemStack var1);
}
