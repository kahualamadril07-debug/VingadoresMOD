package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.item.crafting.PositionedStack (1.7.10). */
import net.minecraft.world.item.ItemStack;

public class PositionedStack {
   public ItemStack item;
   public int slot;

   public PositionedStack(ItemStack item, int slot) {
      this.item = item;
      this.slot = slot;
   }

   public ItemStack getStack() {
      return this.item;
   }
}
