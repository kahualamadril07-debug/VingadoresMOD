package com.fiskmods.heroes.nei;

import codechicken.nei.recipe.ShapelessRecipeHandler;
import codechicken.nei.recipe.ShapelessRecipeHandler.CachedShapelessRecipe;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

public class RecipeHandlerVialArrow extends ShapelessRecipeHandler {
   public RecipeHandlerVialArrow() {
   }

   public String getRecipeName() {
      return StatCollector.func_74838_a("recipe.vial_arrow");
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("crafting") && this.getClass() == RecipeHandlerVialArrow.class) {
         List<ItemStack> subItems = new ArrayList<>();
         Items.field_151068_bn.func_150895_a(Items.field_151068_bn, Items.field_151068_bn.func_77640_w(), subItems);

         for (ItemStack potion : subItems) {
            if (!ItemPotion.func_77831_g(potion.func_77960_j())) {
               ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
               ItemStack potion1 = potion.func_77946_l();
               potion1.func_77964_b(potion.func_77960_j() | 16384);
               ItemTrickArrow.setItem(arrow, potion1);
               this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ArrowTypeManager.NORMAL.makeItem(), potion), arrow));
            }
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (ArrowTypeManager.VIAL.matches(result)) {
         ItemStack potion = ItemTrickArrow.getItem(result);
         if (potion != null) {
            potion = potion.func_77946_l();
            potion.func_77964_b(potion.func_77960_j() & -16385);
            this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ArrowTypeManager.NORMAL.makeItem(), potion), result));
         }
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ArrowTypeManager.NORMAL.matches(ingredient)) {
         List<ItemStack> subItems = new ArrayList<>();
         Items.field_151068_bn.func_150895_a(Items.field_151068_bn, Items.field_151068_bn.func_77640_w(), subItems);

         for (ItemStack potion : subItems) {
            if (!ItemPotion.func_77831_g(potion.func_77960_j())) {
               ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
               ItemStack potion1 = potion.func_77946_l();
               potion1.func_77964_b(potion.func_77960_j() | 16384);
               ItemTrickArrow.setItem(arrow, potion1);
               this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ingredient, potion), arrow));
            }
         }
      } else if (ingredient.func_77973_b() == Items.field_151068_bn && !ItemPotion.func_77831_g(ingredient.func_77960_j())) {
         ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
         ItemStack potion = ingredient.func_77946_l();
         potion.func_77964_b(ingredient.func_77960_j() | 16384);
         ItemTrickArrow.setItem(arrow, potion);
         this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ArrowTypeManager.NORMAL.makeItem(), ingredient), arrow));
      }
   }
}
