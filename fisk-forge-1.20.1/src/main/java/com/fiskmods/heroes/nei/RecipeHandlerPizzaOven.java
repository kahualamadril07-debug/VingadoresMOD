package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.client.compat.GuiDraw;
import com.fiskmods.heroes.common.compat.ItemList;
import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.RecipeTransferRect;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaIngredient;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.client.compat.GL11;

public class RecipeHandlerPizzaOven extends TemplateRecipeHandler {
   public static ArrayList<RecipeHandlerPizzaOven.FuelPair> fuels;

   public RecipeHandlerPizzaOven() {
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(125, 34, 18, 18), "pizza_oven", new Object[0]));
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe.masonry_oven");
   }

   public TemplateRecipeHandler newInstance() {
      if (fuels == null || fuels.isEmpty()) {
         findFuels();
      }

      return super.newInstance();
   }

   private static void findFuels() {
      fuels = new ArrayList<>();

      for (ItemStack item : ItemList.items) {
         if (item.getItem() == Items.coal) {
            int burnTime = TileEntityFurnace.getItemBurnTime(item);
            if (burnTime > 0) {
               fuels.add(new RecipeHandlerPizzaOven.FuelPair(item.copy(), burnTime));
            }
         }
      }
   }

   public String getOverlayIdentifier() {
      return "pizza_oven";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("pizza_oven")) {
         Map<ItemStack, PizzaIngredient> ingredients = PizzaRecipes.INSTANCE.getIngredients();

         for (Entry<ItemStack, PizzaIngredient> e : ingredients.entrySet()) {
            Pizza pizza = new Pizza(e.getKey());
            RecipeHandlerPizzaOven.PizzaRecipe recipe = new RecipeHandlerPizzaOven.PizzaRecipe(pizza, ItemPizza.set(new ItemStack(ModBlocks.pizza), pizza));
            recipe.computeVisuals();
            this.arecipes.add(recipe);
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.getItem() == Item.getItemFromBlock(ModBlocks.pizza) || result.getItem() == Item.getItemFromBlock(ModBlocks.boxedPizza)) {
         Pizza pizza = ItemPizza.get(result);
         if (pizza == null) {
            pizza = new Pizza();
         }

         RecipeHandlerPizzaOven.PizzaRecipe recipe = new RecipeHandlerPizzaOven.PizzaRecipe(pizza, ItemPizza.set(new ItemStack(ModBlocks.pizza), pizza));
         recipe.computeVisuals();
         this.arecipes.add(recipe);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient != null && ingredient.getItem() == ModItems.pizzaBottom) {
         this.loadCraftingRecipes("pizza_oven", ingredient);
      }
   }

   public int recipiesPerPage() {
      return 1;
   }

   public String getGuiTexture() {
      return "fiskheroes:textures/gui/container/masonry_oven_nei.png";
   }

   public void drawBackground(int recipe) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GuiDraw.changeTexture(this.getGuiTexture());
      GuiDraw.drawTexturedModalRect(0, 0, 0, 0, 166, 78);
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(127, 36, 166, 0, 14, 14, 48, 7);
   }

   private static class FuelPair {
      public PositionedStack stack;

      public FuelPair(ItemStack ingred, int burnTime) {
         this.stack = new PositionedStack(ingred, 127, 53, false);
      }
   }

   private class PizzaRecipe extends CachedRecipe {
      private ArrayList<PositionedStack> ingredients;
      private PositionedStack result;

      public PizzaRecipe(Pizza pizza, ItemStack output) {
         super(RecipeHandlerPizzaOven.this);
         this.result = new PositionedStack(output, 127, 13);
         this.ingredients = new ArrayList<>();
         this.ingredients.add(new PositionedStack(new ItemStack(ModItems.pizzaBottom), 57, 43));

         for (int i = 0; i < pizza.stacks.length; i++) {
            this.ingredients.add(new PositionedStack(pizza.stacks[i], 30 + i * 18, 25));
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RecipeHandlerPizzaOven.this.cycleticks / 48, this.ingredients);
      }

      public PositionedStack getResult() {
         return this.result;
      }

      public PositionedStack getOtherStack() {
         return RecipeHandlerPizzaOven.fuels.get(RecipeHandlerPizzaOven.this.cycleticks / 48 % RecipeHandlerPizzaOven.fuels.size()).stack;
      }

      public void computeVisuals() {
         for (PositionedStack p : this.ingredients) {
            p.generatePermutations();
         }
      }
   }
}
