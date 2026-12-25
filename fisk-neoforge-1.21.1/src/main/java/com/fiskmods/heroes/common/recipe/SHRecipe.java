package com.fiskmods.heroes.common.recipe;

import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de IRecipe (1.7.10): base das receitas especiais do mod — API original preservada
 * (func_77569_a/func_77572_b/func_77570_a/func_77571_b → matches/craft/getSize/getResult);
 * registro no RecipeManager (CustomRecipe 1.21.1) na fase 7.
 */
public abstract class SHRecipe {
   public SHRecipe() {
   }

   /** fiel: func_77569_a(inventory, world) */
   public abstract boolean matches(CraftingContainer inventory, Level world);

   /** fiel: func_77572_b(inventory) */
   public abstract ItemStack craft(CraftingContainer inventory);

   /** fiel: func_77570_a() — tamanho da grade */
   public int getSize() {
      return 3;
   }

   /** fiel: func_77571_b() — resultado do livro de receitas */
   public abstract ItemStack getResult();

   /** fiel: inventory.func_70302_i_() */
   protected static int slots(CraftingContainer inventory) {
      return inventory.getContainerSize();
   }

   /** fiel: inventory.func_70301_a(i) */
   protected static ItemStack get(CraftingContainer inventory, int i) {
      ItemStack s = inventory.getItem(i);
      return s.isEmpty() ? null : s;
   }
}
