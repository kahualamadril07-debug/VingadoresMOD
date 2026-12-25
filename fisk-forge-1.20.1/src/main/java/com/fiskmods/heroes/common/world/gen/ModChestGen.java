package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.WeightedRandomChestContent;
import com.fiskmods.heroes.common.compat.ChestGenHooks;

public class ModChestGen {
   public static final String PIZZERIA_CHEST = "fiskheroes.pizzeriaChest";

   public ModChestGen() {
   }

   public static void register() {
      ChestGenHooks.addItem("dungeonChest", new WeightedRandomChestContent(ModItems.gameboiiCartridge, 0, 1, 1, 2));
      ChestGenHooks.addItem("pyramidDesertyChest", new WeightedRandomChestContent(ModItems.gameboiiCartridge, 0, 1, 1, 1));
      ChestGenHooks.addItem("pyramidDesertyChest", new WeightedRandomChestContent(ModItems.tutridiumGem, 0, 1, 4, 2));
      int i = PizzaRecipes.INSTANCE.getIngredients().size();
      ChestGenHooks info = ChestGenHooks.getInfo("fiskheroes.pizzeriaChest");
      info.setMin(5);
      info.setMin(9);
      info.addItem(new WeightedRandomChestContent(ModItems.tomato, 0, 1, 2, i * 2));
      info.addItem(new WeightedRandomChestContent(ModItems.tomatoSeeds, 0, 1, 5, i * 4));
      info.addItem(new WeightedRandomChestContent(ModItems.pizzaDough, 0, 1, 3, i * 2));
      info.addItem(new WeightedRandomChestContent(ModItems.tomatoSauce, 0, 1, 1, i));
      info.addItem(new WeightedRandomChestContent(Items.water_bucket, 0, 1, 1, i));
      info.addItem(new WeightedRandomChestContent(Items.sugar, 0, 1, 3, i * 2));
      info.addItem(new WeightedRandomChestContent(Items.wheat, 0, 1, 3, i * 2));

      for (ItemStack stack : PizzaRecipes.INSTANCE.getIngredients().keySet()) {
         stack = stack.copy();
         if (stack.getDamageValue() == 32767) {
            stack.setMetadata(0);
         }

         info.addItem(new WeightedRandomChestContent(stack, 1, 1, 1));
      }
   }
}
