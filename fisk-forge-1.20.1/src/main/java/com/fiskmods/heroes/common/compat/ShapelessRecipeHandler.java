package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.List;

/** Stub fiel de codechicken.nei.recipe.ShapelessRecipeHandler. */
public class ShapelessRecipeHandler {
   public List arecipes = new ArrayList();
   public String getRecipeName() { return ""; }
   public void loadCraftingRecipes(String outputId, Object... results) { }
   public void loadUsageRecipes(String inputId, Object... ingredients) { }

   public static class CachedShapelessRecipe {
      public Object result;
      public List ingredients = new ArrayList();
   }
}
