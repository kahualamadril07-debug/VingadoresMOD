package com.fiskmods.heroes.common.recipe;

import net.minecraft.world.item.ItemStack;

/** Port fiel de IManualRecipe (1.7.10): receita manual do livro — interface original; GUI do livro na fase 4. */
public interface IManualRecipe {
   void putStacks(ItemStack output, ItemStack[] stacks);

   ItemStack getRecipeOutput();
}
