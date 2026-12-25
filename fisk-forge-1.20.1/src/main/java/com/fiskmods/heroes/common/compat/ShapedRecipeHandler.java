package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.List;

/** Stub fiel de codechicken.nei.recipe.ShapedRecipeHandler. */
public class ShapedRecipeHandler {
   public List arecipes = new ArrayList();
   public String getRecipeName() { return ""; }
   public void loadCraftingRecipes(String outputId, Object... results) { }
   public void loadUsageRecipes(String inputId, Object... ingredients) { }

   public static class CachedShapedRecipe {
      public Object result;
      public List ingredients = new ArrayList();
      public int width;
      public int height;
   }
}
