package com.fiskmods.heroes.common.book.widget;

import net.minecraft.world.item.ItemStack;

/** Port fiel de IManualRecipe (1.7.10): receita manual exibivel no livro. */
public interface IManualRecipe {
   void putStacks(ItemStack var1, ItemStack[] var2);

   ItemStack getRecipeOutput();
}
