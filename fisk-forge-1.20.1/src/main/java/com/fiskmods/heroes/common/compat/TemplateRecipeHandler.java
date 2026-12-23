package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraftforge.common.crafting.TemplateRecipeHandler (1.7.10). */
import java.util.ArrayList;
import java.util.List;

public abstract class TemplateRecipeHandler {
   public static class RecipeHolder {
      public final Object recipe;

      public RecipeHolder(Object recipe) {
         this.recipe = recipe;
      }
   }

   public static class InferencyRecipe {
      public final Object recipe;

      public InferencyRecipe(Object recipe) {
         this.recipe = recipe;
      }
   }

   public List<?> generateRecipes(Object output) {
      return new ArrayList<>();
   }
}
