package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/** Stub fiel de net.minecraftforge.oredict.ShapedOreRecipe (1.7.10). */
public class ShapedOreRecipe {
   private final ItemStack output;
   public ShapedOreRecipe(ItemStack result, Object... recipe) { this.output = result; }
   public ItemStack getRecipeOutput() { return this.output; }
   public Object[] getInput() { return new Object[0]; }
   public int getRecipeSize() { return 0; }
}
