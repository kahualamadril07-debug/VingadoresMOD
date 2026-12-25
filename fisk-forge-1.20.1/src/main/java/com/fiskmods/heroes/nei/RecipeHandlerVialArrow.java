package com.fiskmods.heroes.nei;

import com.fiskmods.heroes.common.compat.ShapelessRecipeHandler;
import com.fiskmods.heroes.common.compat.ShapelessRecipeHandler.CachedShapelessRecipe;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.I18n;

public class RecipeHandlerVialArrow extends ShapelessRecipeHandler {
   public RecipeHandlerVialArrow() {
   }

   public String getRecipeName() {
      return Language.translateToLocal("recipe.vial_arrow");
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("crafting") && this.getClass() == RecipeHandlerVialArrow.class) {
         List<ItemStack> subItems = new ArrayList<>();
         Items.potionitem.getSubItems(Items.potionitem, Items.potionitem.getCreativeTab(), subItems);

         for (ItemStack potion : subItems) {
            if (!PotionItem.isSplash(potion.getDamageValue())) {
               ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
               ItemStack potion1 = potion.copy();
               potion1.setMetadata(potion.getDamageValue() | 16384);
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
            potion = potion.copy();
            potion.setMetadata(potion.getDamageValue() & -16385);
            this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ArrowTypeManager.NORMAL.makeItem(), potion), result));
         }
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ArrowTypeManager.NORMAL.matches(ingredient)) {
         List<ItemStack> subItems = new ArrayList<>();
         Items.potionitem.getSubItems(Items.potionitem, Items.potionitem.getCreativeTab(), subItems);

         for (ItemStack potion : subItems) {
            if (!PotionItem.isSplash(potion.getDamageValue())) {
               ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
               ItemStack potion1 = potion.copy();
               potion1.setMetadata(potion.getDamageValue() | 16384);
               ItemTrickArrow.setItem(arrow, potion1);
               this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ingredient, potion), arrow));
            }
         }
      } else if (ingredient.getItem() == Items.potionitem && !PotionItem.isSplash(ingredient.getDamageValue())) {
         ItemStack arrow = ArrowTypeManager.VIAL.makeItem();
         ItemStack potion = ingredient.copy();
         potion.setMetadata(ingredient.getDamageValue() | 16384);
         ItemTrickArrow.setItem(arrow, potion);
         this.arecipes.add(new CachedShapelessRecipe(this, Arrays.asList(ArrowTypeManager.NORMAL.makeItem(), ingredient), arrow));
      }
   }
}
