package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.common.compat.NEIServerUtils;
import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.RecipeTransferRect;
import com.fiskmods.heroes.client.gui.GuiAlloySmeltery;
import com.fiskmods.heroes.common.recipe.AlloyRecipes;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import com.fiskmods.heroes.client.compat.GuiContainer;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.I18n;

public class RecipeHandlerAlloySmeltery extends TemplateRecipeHandler {
   public RecipeHandlerAlloySmeltery() {
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(78, 34, 18, 18), "alloy_smeltery", new Object[0]));
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return GuiAlloySmeltery.class;
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe.alloy_smeltery");
   }

   public String getOverlayIdentifier() {
      return "alloy_smeltery";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("alloy_smeltery")) {
         Map<AlloyRecipes.AlloyRecipe, ItemStack> recipes = AlloyRecipes.INSTANCE.getSmeltingList();

         for (Entry<AlloyRecipes.AlloyRecipe, ItemStack> e : recipes.entrySet()) {
            RecipeHandlerAlloySmeltery.AlloyPair recipe = new RecipeHandlerAlloySmeltery.AlloyPair(e.getKey(), e.getValue());
            recipe.computeVisuals();
            this.arecipes.add(recipe);
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<AlloyRecipes.AlloyRecipe, ItemStack> recipes = AlloyRecipes.INSTANCE.getSmeltingList();

      for (Entry<AlloyRecipes.AlloyRecipe, ItemStack> e : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType(e.getValue(), result)) {
            RecipeHandlerAlloySmeltery.AlloyPair recipe = new RecipeHandlerAlloySmeltery.AlloyPair(e.getKey(), e.getValue());
            recipe.computeVisuals();
            this.arecipes.add(recipe);
         }
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient != null && ingredient.getItem() == Items.blaze_powder) {
         this.loadCraftingRecipes("alloy_smeltery", ingredient);
      } else {
         Map<AlloyRecipes.AlloyRecipe, ItemStack> recipes = AlloyRecipes.INSTANCE.getSmeltingList();

         for (Entry<AlloyRecipes.AlloyRecipe, ItemStack> e : recipes.entrySet()) {
            if (NEIServerUtils.areStacksSameTypeCrafting(e.getKey().input1, ingredient)
               || NEIServerUtils.areStacksSameTypeCrafting(e.getKey().input2, ingredient)) {
               RecipeHandlerAlloySmeltery.AlloyPair recipe = new RecipeHandlerAlloySmeltery.AlloyPair(e.getKey(), e.getValue());
               recipe.computeVisuals();
               this.arecipes.add(recipe);
            }
         }
      }
   }

   public String getGuiTexture() {
      return "fiskheroes:textures/gui/container/alloy_smeltery.png";
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(80, 35, 176, 0, 14, 14, 48, 3);
      this.drawProgressBar(78, 52, 176, 14, 18, 4, 384, 4);
   }

   private class AlloyPair extends CachedRecipe {
      private ArrayList<PositionedStack> ingredients;
      private PositionedStack result;
      private PositionedStack fuel;

      public AlloyPair(AlloyRecipes.AlloyRecipe ingred, ItemStack output) {
         super(RecipeHandlerAlloySmeltery.this);
         this.result = new PositionedStack(output, 111, 23);
         this.fuel = new PositionedStack(new ItemStack(Items.blaze_powder), 34, 28);
         this.ingredients = new ArrayList<>();
         this.ingredients.add(new PositionedStack(ingred.input1, 62, 8));
         this.ingredients.add(new PositionedStack(ingred.input2, 80, 8));
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RecipeHandlerAlloySmeltery.this.cycleticks / 48, this.ingredients);
      }

      public PositionedStack getResult() {
         return this.result;
      }

      public PositionedStack getOtherStack() {
         return this.fuel;
      }

      public void computeVisuals() {
         for (PositionedStack p : this.ingredients) {
            p.generatePermutations();
         }
      }
   }
}
