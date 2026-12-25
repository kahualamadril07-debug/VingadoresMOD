package com.fiskmods.heroes.common.book.widget;

import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Port fiel de IItemListEntry (1.7.10): entrada de lista do livro de heróis — assinaturas originais (GUI na fase 5). */
public interface IItemListEntry {
   void getListItems(Item var1, net.minecraft.world.item.CreativeModeTab var2, List var3);

   String getPageLink(ItemStack var1);
}
