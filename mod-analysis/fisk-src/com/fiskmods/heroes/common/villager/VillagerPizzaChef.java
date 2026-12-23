package com.fiskmods.heroes.common.villager;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.util.SaveHelper;
import cpw.mods.fml.common.registry.VillagerRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry.IVillageTradeHandler;
import java.util.Random;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public enum VillagerPizzaChef implements IVillageTradeHandler {
   INSTANCE;

   VillagerPizzaChef() {
   }

   public void manipulateTradesForVillager(EntityVillager villager, MerchantRecipeList recipeList, Random rand) {
      VillagerRegistry.addEmeraldBuyRecipe(
         villager, recipeList, rand, Item.func_150898_a(Blocks.field_150336_V), SHReflection.adjustProbability(villager, 0.5F), 2, 5
      );
      VillagerRegistry.addEmeraldBuyRecipe(villager, recipeList, rand, ModItems.tomato, SHReflection.adjustProbability(villager, 0.8F), 18, 25);
      VillagerRegistry.addEmeraldSellRecipe(villager, recipeList, rand, ModItems.tomato, SHReflection.adjustProbability(villager, 0.8F), 1, 3);
      VillagerRegistry.addEmeraldSellRecipe(villager, recipeList, rand, ModItems.tomatoSauce, SHReflection.adjustProbability(villager, 0.3F), 1, 3);
      VillagerRegistry.addEmeraldSellRecipe(villager, recipeList, rand, ModItems.pizzaDough, SHReflection.adjustProbability(villager, 0.4F), 1, 3);
      VillagerRegistry.addEmeraldSellRecipe(
         villager, recipeList, rand, Item.func_150898_a(ModBlocks.pizzaOven), SHReflection.adjustProbability(villager, 0.3F), 1, 1
      );

      for (int i = rand.nextInt(3); i >= 0; i--) {
         this.addPizzaTrade(villager, recipeList, rand, rand.nextInt(4));
      }

      if (rand.nextInt(200) == 0) {
         ItemStack book = new ItemStack(Items.field_151164_bB);
         book.func_77982_d(
            SaveHelper.fromJson("{pages:[\"I'm being held against my will!\",\"At nightfall, burn the village.\"],title:\"Don't tell anyone\",author:Guiseppe}")
         );
         recipeList.add(new MerchantRecipe(new ItemStack(Items.field_151099_bA), book));
      }
   }

   public void addPizzaTrade(EntityVillager villager, MerchantRecipeList recipeList, Random rand, int toppings) {
      ItemStack out = ItemPizza.set(new ItemStack(ModBlocks.pizza), Pizza.generate(rand, toppings));
      if (rand.nextInt(3) == 0) {
         String[] astring = new String[]{
            "di Venezia",
            "di Roma",
            "di Napoli",
            "di Palermo",
            "d'America",
            "d'Orlando",
            "di Milano",
            "di Chicago",
            "di Primavera",
            "del Giorno",
            "del Manzo",
            "del Pomodoro",
            "del Pane",
            "della Luna",
            "della Mucca",
            "della Gioia",
            "della Chiara",
            "dell'Amore",
            "della Biblioteca",
            "delle Scarpe",
            "delle Donne",
            "delle Scimmie",
            "dello Zoo",
            "dei Libri",
            "dei Bambini",
            "degli Uomini",
            "degli Uccelli"
         };
         out.func_151001_c("Pizza " + astring[rand.nextInt(astring.length)]);
      }

      int price = 4 + rand.nextInt(2 + toppings);
      recipeList.add(new MerchantRecipe(new ItemStack(ModItems.pizzaBottom), new ItemStack(Items.field_151166_bC, price), out));
   }
}
