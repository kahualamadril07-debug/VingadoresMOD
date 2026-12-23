package com.fiskmods.heroes.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletComponentRegistry;
import com.fiskmods.heroes.common.item.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

public class RecipeHandlerBulletPress extends TemplateRecipeHandler {
   public RecipeHandlerBulletPress() {
   }

   public String getRecipeName() {
      return StatCollector.func_74838_a("recipe.bullet_press");
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.func_77973_b() == ModItems.bullet) {
         this.arecipes.add(new RecipeHandlerBulletPress.CachedBulletRecipe(result));
      }
   }

   public String getGuiTexture() {
      return "fiskheroes:textures/gui/container/bullet_press_nei.png";
   }

   public void drawBackground(int recipe) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GuiDraw.changeTexture(this.getGuiTexture());
      GuiDraw.drawTexturedModalRect(0, 0, 0, 0, 166, 66);
   }

   public class CachedBulletRecipe extends CachedRecipe {
      public final ArrayList<PositionedStack> ingredients;
      public final PositionedStack result;

      public CachedBulletRecipe(ItemStack stack) {
         super(RecipeHandlerBulletPress.this);
         this.result = new PositionedStack(new ItemStack(stack.func_77973_b(), 8, stack.func_77960_j()), 103, 25);
         this.ingredients = new ArrayList<>();

         for (BulletComponentRegistry.BulletComponent<?> c : Bullet.get(stack).getComponents()) {
            this.ingredients.add(new PositionedStack(new ItemStack(c.getItem(), 1, 32767), 43, 7 + this.ingredients.size() * 18, true));
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RecipeHandlerBulletPress.this.cycleticks / 20, this.ingredients);
      }

      public PositionedStack getResult() {
         this.result.setPermutationToRender(RecipeHandlerBulletPress.this.cycleticks / 20 % this.result.items.length);
         return this.result;
      }
   }
}
