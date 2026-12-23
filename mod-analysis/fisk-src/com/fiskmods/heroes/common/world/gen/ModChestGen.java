package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;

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
      info.addItem(new WeightedRandomChestContent(Items.field_151131_as, 0, 1, 1, i));
      info.addItem(new WeightedRandomChestContent(Items.field_151102_aT, 0, 1, 3, i * 2));
      info.addItem(new WeightedRandomChestContent(Items.field_151015_O, 0, 1, 3, i * 2));

      for (ItemStack stack : PizzaRecipes.INSTANCE.getIngredients().keySet()) {
         stack = stack.func_77946_l();
         if (stack.func_77960_j() == 32767) {
            stack.func_77964_b(0);
         }

         info.addItem(new WeightedRandomChestContent(stack, 1, 1, 1));
      }
   }
}
