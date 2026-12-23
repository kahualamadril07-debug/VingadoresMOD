package com.fiskmods.heroes.common.book.widget;

import net.minecraft.world.item.ItemStack;

public interface IManualRecipe {
   void putStacks(ItemStack var1, ItemStack[] var2);

   ItemStack getRecipeOutput();
}
