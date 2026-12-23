package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.book.widget.IManualRecipe;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public enum ManualRecipeVialArrow implements IManualRecipe {
   INSTANCE;

   ManualRecipeVialArrow() {
   }

   @Override
   public void putStacks(ItemStack output, ItemStack[] stacks) {
      stacks[0] = ArrowTypeManager.NORMAL.makeItem();
      stacks[1] = new ItemStack(Items.field_151068_bn, 1, 0);
      stacks[1].func_151001_c(I18n.func_135052_a("book.metahumanLog.potionAny", new Object[0]));
      ItemStack potion = stacks[1].func_77946_l();
      potion.func_77964_b(potion.func_77960_j() | 16384);
      ItemTrickArrow.setItem(output, potion);
   }

   @Override
   public ItemStack getRecipeOutput() {
      return ArrowTypeManager.VIAL.makeItem();
   }
}
