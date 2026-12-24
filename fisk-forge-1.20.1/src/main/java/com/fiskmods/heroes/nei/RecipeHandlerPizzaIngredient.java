package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.client.compat.GuiDraw;
import com.fiskmods.heroes.common.compat.NEIServerUtils;
import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.recipe.pizza.FlavorAttributes;
import com.fiskmods.heroes.common.recipe.pizza.PizzaEffect;
import com.fiskmods.heroes.common.recipe.pizza.PizzaIngredient;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.Map.Entry;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.util.StringUtil;

public class RecipeHandlerPizzaIngredient extends TemplateRecipeHandler {
   public RecipeHandlerPizzaIngredient() {
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe.pizza_ingredient");
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<ItemStack, PizzaIngredient> ingredients = PizzaRecipes.INSTANCE.getIngredients();
      new ArrayList();
      RecipeHandlerPizzaIngredient.IngredientPair pair = null;

      for (Entry<ItemStack, PizzaIngredient> e : ingredients.entrySet()) {
         RecipeHandlerPizzaIngredient.IngredientPair recipe = new RecipeHandlerPizzaIngredient.IngredientPair(e.getKey(), e.getValue());
         if (NEIServerUtils.areStacksSameTypeCrafting(e.getKey(), ingredient)) {
            pair = recipe;
         } else {
            this.arecipes.add(recipe);
         }
      }

      if (pair != null) {
         this.arecipes.add(0, pair);
      } else {
         this.arecipes.clear();
      }
   }

   public int recipiesPerPage() {
      return 1;
   }

   public String getGuiTexture() {
      return "missingno";
   }

   public void drawBackground(int recipe) {
      RecipeHandlerPizzaIngredient.IngredientPair pair = (RecipeHandlerPizzaIngredient.IngredientPair)this.arecipes.get(recipe);
      if (pair != null) {
         new ArrayList();
         if (pair.ingredient != null) {
            int c1 = -11184811;
            int c2 = -14606047;
            int w = 8 + GuiDraw.getStringWidth(pair.flavors);
            int x = 8;
            int y = 5;
            GuiDraw.renderGradientBackground(5, 3, 18, 18, c1, 0);
            GuiDraw.fill(23, y - 2, w - 1, 12, c1);
            GuiDraw.fill(23, y - 1, w, 10, c2);
            if (pair.ingredient.mask > 0) {
               y += 25;
            }

            if (pair.ingredient.amplifier > 0) {
               y += 25;
            }

            w = 0;

            for (String s : pair.effects) {
               w = Math.max(GuiDraw.getStringWidth(s), w);
            }

            if (!pair.effects.isEmpty()) {
               int h = 4 + 10 * pair.effects.size();
               w += 7;
               x -= 4;
               y += 24;
               GuiDraw.fill(x + 1, y, w - 2, h, c1);
               GuiDraw.fill(x, y + 1, w, h - 2, c1);
               GuiDraw.fill(x + 1, y + 1, w - 2, h - 2, c2);
            }
         }
      }
   }

   public void drawForeground(int recipe) {
      RecipeHandlerPizzaIngredient.IngredientPair pair = (RecipeHandlerPizzaIngredient.IngredientPair)this.arecipes.get(recipe);
      if (pair != null) {
         new ArrayList();
         if (pair.ingredient != null) {
            int x = 8;
            int y = 5;
            GuiDraw.drawString(pair.flavors, 28, y, -1, false);
            if (pair.masks.length() > 0) {
               y += 25;
               GuiDraw.drawString(I18n.format("tooltip.pizza.masks", new Object[0]), x, y, -8355712, false);
               GuiDraw.drawString(pair.masks, x, y + 10, -12566464, false);
            }

            if (pair.amplifies.length() > 0) {
               y += 25;
               GuiDraw.drawString(I18n.format("tooltip.pizza.amplifies", new Object[0]), x, y, -8355712, false);
               GuiDraw.drawString(pair.amplifies, x, y + 10, -12566464, false);
            }

            if (!pair.effects.isEmpty()) {
               y += 27;

               for (int i = 0; i < pair.effects.size(); i++) {
                  GuiDraw.drawString(pair.effects.get(i), x, y + i * 10, -12566464, false);
               }
            }
         }
      }
   }

   public StringJoiner getFlavors(int flavors) {
      StringJoiner j = new StringJoiner(", ");
      FlavorAttributes.getFlavors(flavors).forEach(t -> j.add(I18n.format("tooltip.pizza.flavor." + t, new Object[0])));
      return j;
   }

   private class IngredientPair extends CachedRecipe {
      private PizzaIngredient ingredient;
      private PositionedStack result;
      private final List<String> effects;
      private final String flavors;
      private final String masks;
      private final String amplifies;

      public IngredientPair(ItemStack stack, PizzaIngredient ingred) {
         super(RecipeHandlerPizzaIngredient.this);
         this.result = new PositionedStack(stack, 6, 4, true);
         this.ingredient = ingred;
         this.flavors = RecipeHandlerPizzaIngredient.this.getFlavors(ingred.flavor).toString();
         this.masks = RecipeHandlerPizzaIngredient.this.getFlavors(ingred.mask).toString();
         this.amplifies = RecipeHandlerPizzaIngredient.this.getFlavors(ingred.amplifier).toString();
         this.effects = new ArrayList<>();

         for (Entry<PizzaEffect, Integer> e : ingred.effects.entrySet()) {
            int amplified = (ingred.amplifier & e.getValue()) > 0 ? 1 : 0;
            String s = e.getKey().getDescription(amplified);
            if (!StringUtil.isNullOrEmpty(s)) {
               this.effects
                  .add(
                     s
                        + EnumChatFormatting.DARK_GRAY
                        + " - "
                        + EnumChatFormatting.DARK_GREEN
                        + I18n.format(
                           "tooltip.pizza.flavor." + FlavorAttributes.getFlavors(e.getValue()).stream().findFirst().orElse("unknown"), new Object[0]
                        )
                  );
            }
         }
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
