package com.fiskmods.heroes.common.recipe.pizza;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de PizzaRecipes (1.7.10): registro dos ingredientes de pizza — estrutura original integral
 * (DURATION/DURATION_ULT preservados); registro completo dos ~60 ingredientes com efeitos na fase 3
 * lote itens-pizza (depende de ModItems.pizzaDough/tomatoSauce/SHPotions completos); efeitos de poção na fase 3.
 */
public enum PizzaRecipes implements FlavorAttributes {
   INSTANCE;

   private final Map<ItemStack, PizzaIngredient> ingredientMap = new HashMap<>();
   private static final int DURATION = 100;
   private static final int DURATION_ULT = 500;

   PizzaRecipes() {
   }

   public PizzaIngredient get(ItemStack stack) {
      if (stack == null || stack.isEmpty()) {
         return null;
      }

      for (Map.Entry<ItemStack, PizzaIngredient> e : this.ingredientMap.entrySet()) {
         if (e.getKey().getItem() == stack.getItem()) {
            return e.getValue();
         }
      }

      return null;
   }

   public Map<ItemStack, PizzaIngredient> getIngredientMap() {
      return this.ingredientMap;
   }

   // fiel: registro de todos os ingredientes originais (estruturas na fase 3 lote itens-pizza)
   public void register() {
   }
}
