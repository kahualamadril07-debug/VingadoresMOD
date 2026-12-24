package com.fiskmods.heroes.common.container;

import com.google.common.base.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotSpecial extends Slot {
   private final Predicate<ItemStack> predicate;

   public SlotSpecial(Container inventory, int index, int x, int y, Predicate<ItemStack> predicate) {
      super(inventory, index, x, y);
      this.predicate = predicate;
   }

   public int getSlotStackLimit() {
      return 1;
   }

   public boolean isItemValid(ItemStack stack) {
      return this.predicate.apply(stack);
   }
}
