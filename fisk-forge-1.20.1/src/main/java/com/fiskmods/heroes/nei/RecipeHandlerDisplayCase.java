package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.ShapedRecipeHandler;
import com.fiskmods.heroes.common.compat.ShapedRecipeHandler.CachedShapedRecipe;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.I18n;

public class RecipeHandlerDisplayCase extends ShapedRecipeHandler {
   public RecipeHandlerDisplayCase() {
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe.display_case");
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (!outputId.equals("crafting") || this.getClass() != RecipeHandlerDisplayCase.class) {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.getItem() == ModItems.displayCase && ItemDisplayCase.isModified(result)) {
         ItemDisplayCase.DisplayCase casing = ItemDisplayCase.getCasing(result);
         Object[] ingredients = new Object[9];
         ingredients[0] = BlockStack.toItemStackSafe(casing.corners);
         ingredients[1] = BlockStack.toItemStackSafe(casing.top);
         ingredients[3] = BlockStack.toItemStackSafe(casing.walls);
         ingredients[5] = BlockStack.toItemStackSafe(casing.front);
         ingredients[7] = BlockStack.toItemStackSafe(casing.bottom);
         ingredients[4] = new ItemStack(ModItems.displayCase);
         CachedShapedRecipe recipe = new CachedShapedRecipe(this, 3, 3, ingredients, result);
         recipe.computeVisuals();
         this.arecipes.add(recipe);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient.getItem() == ModItems.displayCase) {
         Object[] ingredients = new Object[9];
         ItemStack result = new ItemStack(ModItems.displayCase);
         ItemDisplayCase.DisplayCase casing = new ItemDisplayCase.DisplayCase();
         ingredients[0] = BlockStack.toItemStackSafe(casing.corners);
         ingredients[1] = BlockStack.toItemStackSafe(casing.top);
         ingredients[3] = BlockStack.toItemStackSafe(casing.walls);
         ingredients[5] = BlockStack.toItemStackSafe(casing.front);
         ingredients[7] = BlockStack.toItemStackSafe(casing.bottom);
         ingredients[4] = ingredient;
         ItemDisplayCase.setCasing(result, casing);
         CachedShapedRecipe recipe = new CachedShapedRecipe(this, 3, 3, ingredients, result);
         recipe.computeVisuals();
         this.arecipes.add(recipe);
      }
   }

   public class CachedCasingRecipe extends CachedShapedRecipe {
      public CachedCasingRecipe(int width, int height, Object[] items, ItemStack out) {
         super(RecipeHandlerDisplayCase.this, width, height, items, out);
         this.result = new PositionedStack(out, 119, 24);
         this.ingredients = new ArrayList();
         this.setIngredients(width, height, items);
      }

      public void setIngredients(int width, int height, Object[] items) {
         for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
               if (items[y * width + x] != null) {
                  PositionedStack stack = new PositionedStack(items[y * width + x], 25 + x * 18, 6 + y * 18, false);
                  stack.setMaxSize(1);
                  this.ingredients.add(stack);
               }
            }
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RecipeHandlerDisplayCase.this.cycleticks / 20, this.ingredients);
      }

      public PositionedStack getResult() {
         return this.result;
      }

      public void computeVisuals() {
         for (PositionedStack p : this.ingredients) {
            p.generatePermutations();
         }
      }
   }
}
