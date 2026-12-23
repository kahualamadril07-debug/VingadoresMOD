package com.fiskmods.heroes.common.book;

import net.minecraft.world.item.ItemStack;

public class PageItemList extends Page {
   public Iterable<ItemStack> itemList;
   public int startIndex;

   public PageItemList(Iterable<ItemStack> iterable, int index) {
      this.itemList = iterable;
      this.startIndex = index;
   }
}
