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

   public abstract static class CachedRecipe {
      public void drawRecipe(net.minecraft.client.gui.GuiGraphics gui, int recipeIndex) { }
      public String getOverlayIdentifier() { return ""; }
      public java.util.List<?> getIngredients() { return java.util.Collections.emptyList(); }
      public java.util.List<?> getOtherStacks() { return java.util.Collections.emptyList(); }
   }

   public static class RecipeTransferRect {
      public final int x, y, w, h;
      public RecipeTransferRect(int x, int y, int w, int h) { this.x = x; this.y = y; this.w = w; this.h = h; }
   }

   public java.util.List<CachedRecipe> arecipes = new java.util.ArrayList<>();
}
