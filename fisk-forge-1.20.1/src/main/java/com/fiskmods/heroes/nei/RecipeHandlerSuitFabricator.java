package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.client.compat.GuiDraw;
import com.fiskmods.heroes.common.compat.PositionedStack;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler;
import com.fiskmods.heroes.common.compat.TemplateRecipeHandler.CachedRecipe;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import com.google.common.collect.UnmodifiableIterator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.client.compat.GL11;

public class RecipeHandlerSuitFabricator extends TemplateRecipeHandler {
   private final Predicate<Hero> valid = t -> t.getRecipe() != null && t.isCosmic() == this.isCosmic();

   public RecipeHandlerSuitFabricator() {
   }

   public boolean isCosmic() {
      return false;
   }

   public String getRecipeName() {
      return Language.translateToLocal(this.isCosmic() ? "recipe.cosmic_suit_fabricator" : "recipe.suit_fabricator");
   }

   private void addRecipe(Hero hero) {
      Object[] items = new Object[10];
      int i = 0;
      UnmodifiableIterator recipe = hero.getRecipe().items.entrySet().iterator();

      while (recipe.hasNext()) {
         Entry<FabricatorRecipe.RecipeStack, Integer> e = (Entry<FabricatorRecipe.RecipeStack, Integer>)recipe.next();
         ItemStack stack = new ItemStack(e.getKey().item, e.getValue(), e.getKey().metadata < 0 ? 32767 : e.getKey().metadata);
         stack.setTag(e.getKey().tag);

         while (stack.stackSize > 0 && i < items.length) {
            items[i] = new ItemStack(stack.getItem(), Math.min(stack.stackSize, 64), stack.getDamageValue());
            ((ItemStack)items[i]).setTag(stack.getTag());
            stack.stackSize -= 64;
            i++;
         }
      }

      RecipeHandlerSuitFabricator.CachedFabricatorRecipe recipex = new RecipeHandlerSuitFabricator.CachedFabricatorRecipe(
         hero, ItemSuitDrive.set(new ItemStack(ModItems.suitDrive), Collections.singletonList(hero.getName())), items
      );
      recipex.computeVisuals();
      this.arecipes.add(recipex);
   }

   public void loadCraftingRecipes(ItemStack result) {
      try {
         Hero hero = HeroTracker.getHeroFromArmor(result);
         if (hero != null && hero.getRecipe() != null && hero.isCosmic() == this.isCosmic()) {
            this.addRecipe(hero);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      try {
         if (ingredient.getItem() != ModItems.suitDrive && ingredient.getItem() != ModItems.suitCore) {
            Hero.REGISTRY
               .getValues()
               .stream()
               .filter(this.valid.and(t -> t.getRecipe().items.keySet().stream().anyMatch(u -> u.matches(ingredient))))
               .forEach(this::addRecipe);
         } else {
            Hero.REGISTRY.getValues().stream().filter(this.valid).forEach(this::addRecipe);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   public String getGuiTexture() {
      return "fiskheroes:textures/gui/container/suit_fabricator_nei.png";
   }

   public void drawBackground(int recipe) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GuiDraw.changeTexture(this.getGuiTexture());
      GuiDraw.drawTexturedModalRect(0, 0, 0, 0, 166, 62);
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(8, 49, 0, this.isCosmic() ? 68 : 62, 150, 6, 200, 0);
   }

   public class CachedFabricatorRecipe extends CachedRecipe {
      public final ArrayList<PositionedStack> ingredients;
      public final PositionedStack result;

      public CachedFabricatorRecipe(Hero hero, ItemStack driveStack, Object[] items) {
         super(RecipeHandlerSuitFabricator.this);
         this.result = new PositionedStack(hero.getDefault().createArmor(hero.getCorePieceOfSet()), 142, 16);
         this.ingredients = new ArrayList<>();
         this.ingredients.add(new PositionedStack(new ItemStack(ModItems.suitCore), 8, 25));
         this.ingredients.add(new PositionedStack(driveStack, 8, 7));
         this.setIngredients(items);
      }

      public void setIngredients(Object[] items) {
         for (int i = 0; i < 10; i++) {
            if (items[i] != null) {
               this.ingredients.add(new PositionedStack(items[i], 30 + 18 * (i % 5), 7 + 18 * (i / 5), false));
            }
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RecipeHandlerSuitFabricator.this.cycleticks / 20, this.ingredients);
      }

      public PositionedStack getResult() {
         this.result.setPermutationToRender(RecipeHandlerSuitFabricator.this.cycleticks / 20 % this.result.items.length);
         return this.result;
      }

      public void computeVisuals() {
         for (PositionedStack p : this.ingredients) {
            p.generatePermutations();
         }
      }
   }

   public static class Cosmic extends RecipeHandlerSuitFabricator {
      public Cosmic() {
      }

      @Override
      public boolean isCosmic() {
         return true;
      }
   }
}
