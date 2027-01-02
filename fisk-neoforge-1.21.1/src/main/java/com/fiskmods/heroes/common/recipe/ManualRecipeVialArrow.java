package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.book.widget.IManualRecipe;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Port fiel de ManualRecipeVialArrow (1.7.10): receita manual do livro do herói — lógica original integral; cliente na fase 4. */
public enum ManualRecipeVialArrow implements IManualRecipe {
   INSTANCE;

   ManualRecipeVialArrow() {
   }

   @Override
   public void putStacks(ItemStack output, ItemStack[] stacks) {
      stacks[0] = ArrowTypeManager.NORMAL.makeItem();
      stacks[1] = new ItemStack(Items.POTION);
      stacks[1].set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.translatable("book.metahumanLog.potionAny"));
      ItemStack potion = stacks[1].copy();
      ItemTrickArrow.setItem(output, potion);
   }

   @Override
   public ItemStack getRecipeOutput() {
      return ArrowTypeManager.VIAL.makeItem();
   }
}
