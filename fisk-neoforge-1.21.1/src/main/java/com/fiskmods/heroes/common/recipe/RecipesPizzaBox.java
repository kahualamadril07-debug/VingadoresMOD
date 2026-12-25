package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesPizzaBox (1.7.10): encaixotar pizza — lógica original integral. */
public class RecipesPizzaBox extends SHRecipe {
   public RecipesPizzaBox() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack == null || stack.getItem() != (i == 4 ? ModBlocks.pizza.asItem() : Items.PAPER)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack stack = new ItemStack(ModBlocks.boxedPizza);
      Pizza pizza = (Pizza)ItemPizza.get(get(inventory, 4));
      if (pizza != null) {
         ItemPizza.set(stack, pizza);
      }

      return stack;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModBlocks.boxedPizza);
   }
}
