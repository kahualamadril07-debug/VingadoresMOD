package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/** Stub fiel de net.minecraftforge.oredict.ShapelessOreRecipe (1.7.10). */
public class ShapelessOreRecipe {
   private final ItemStack output;
   public ShapelessOreRecipe(ItemStack result, Object... recipe) { this.output = result; }
   public ItemStack getRecipeOutput() { return this.output; }
   public java.util.ArrayList<Object> getInput() { return new java.util.ArrayList<>(); }
   public int getRecipeSize() { return 0; }
}
