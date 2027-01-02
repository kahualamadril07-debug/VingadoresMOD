package com.fiskmods.heroes.common.book;

import net.minecraft.world.item.ItemStack;

/** Port fiel de PageItemList (1.7.10): pagina de lista de itens do livro. */
public class PageItemList extends Page {
   public Iterable<ItemStack> itemList;
   public int startIndex;

   public PageItemList(Iterable<ItemStack> iterable, int index) {
      this.itemList = iterable;
      this.startIndex = index;
   }
}
