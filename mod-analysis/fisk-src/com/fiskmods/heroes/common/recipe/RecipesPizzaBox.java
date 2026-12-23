package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesPizzaBox implements IRecipe {
   public RecipesPizzaBox() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack == null || stack.func_77973_b() != (i == 4 ? Item.func_150898_a(ModBlocks.pizza) : Items.field_151121_aF)) {
            return false;
         }
      }

      return true;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack stack = new ItemStack(ModBlocks.boxedPizza);
      Pizza pizza = ItemPizza.get(inventory.func_70301_a(4));
      if (pizza != null) {
         ItemPizza.set(stack, pizza);
      }

      return stack;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModBlocks.boxedPizza);
   }
}
