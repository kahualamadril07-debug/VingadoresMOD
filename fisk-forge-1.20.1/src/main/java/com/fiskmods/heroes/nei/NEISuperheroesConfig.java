package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.common.compat.api.API;
import com.fiskmods.heroes.common.compat.api.IConfigureNEI;
import com.fiskmods.heroes.common.compat.ICraftingHandler;
import com.fiskmods.heroes.common.compat.IUsageHandler;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class NEISuperheroesConfig implements IConfigureNEI {
   public NEISuperheroesConfig() {
   }

   public void loadConfig() {
      registerHandler(new RecipeHandlerSuitFabricator());
      registerHandler(new RecipeHandlerSuitFabricator.Cosmic());
      registerHandler(new RecipeHandlerVialArrow());
      registerHandler(new RecipeHandlerDisplayCase());
      registerHandler(new RecipeHandlerBattery());
      registerHandler(new RecipeHandlerAlloySmeltery());
      registerHandler(new RecipeHandlerPizzaOven());
      registerHandler(new RecipeHandlerPizzaIngredient());
      registerHandler(new RecipeHandlerBulletPress());
      registerHandler(new RecipeHandlerBulletComponent.Tip());
      registerHandler(new RecipeHandlerBulletComponent.Casing());
      registerHandler(new RecipeHandlerBulletComponent.Propellant());

      for (Item item : RegistryBuilder.exceptions) {
         API.hideItem(new ItemStack(item, 1, 32767));
      }

      RegistryBuilder.exceptions = null;
   }

   public static void registerHandler(Object obj) {
      if (obj instanceof ICraftingHandler) {
         API.registerRecipeHandler((ICraftingHandler)obj);
      }

      if (obj instanceof IUsageHandler) {
         API.registerUsageHandler((IUsageHandler)obj);
      }
   }

   public String getName() {
      return "Fisk's Superheroes NEI Plugin";
   }

   public String getVersion() {
      return "2.4.0";
   }
}
