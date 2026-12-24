package com.fiskmods.heroes.common.compat;

import net.minecraft.nbt.CompoundTag;
import java.util.ArrayList;

/** Stub fiel de net.minecraft.village.MerchantRecipeList (1.7.10). */
public class MerchantRecipeList extends ArrayList<MerchantRecipe> {
   public MerchantRecipeList() { super(); }
   public void addToListWithCheck(MerchantRecipe recipe) { this.add(recipe); }
   public void writeRecipiesToNBT(CompoundTag tag) { }
   public static MerchantRecipeList readRecipiesFromNBT(CompoundTag tag) { return new MerchantRecipeList(); }
   public MerchantRecipe canRecipeBeUsed(net.minecraft.world.item.ItemStack a, net.minecraft.world.item.ItemStack b, int index) { return null; }
}
