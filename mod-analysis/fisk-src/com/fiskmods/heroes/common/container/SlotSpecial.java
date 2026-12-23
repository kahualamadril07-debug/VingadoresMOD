package com.fiskmods.heroes.common.container;

import com.google.common.base.Predicate;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class SlotSpecial extends Slot {
   private final Predicate<ItemStack> predicate;

   public SlotSpecial(IInventory inventory, int index, int x, int y, Predicate<ItemStack> predicate) {
      super(inventory, index, x, y);
      this.predicate = predicate;
   }

   public int func_75219_a() {
      return 1;
   }

   public boolean func_75214_a(ItemStack stack) {
      return this.predicate.apply(stack);
   }
}
