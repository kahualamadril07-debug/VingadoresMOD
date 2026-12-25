package com.fiskmods.heroes.common.compat;

import net.minecraft.world.item.ItemStack;

/** Interface fiel de net.minecraft.inventory.IInventory (1.7.10) — removida no 1.20.1. */
public interface IInventory {
   int getSizeInventory();
   ItemStack getStackInSlot(int slot);
   ItemStack decrStackSize(int slot, int amount);
   ItemStack removeStackFromSlot(int slot);
   void setInventorySlotContents(int slot, ItemStack stack);
   int getInventoryStackLimit();
   void markDirty();
   boolean isUseableByPlayer(Object player);
   void openInventory();
   void closeInventory();
   boolean isItemValidForSlot(int slot, ItemStack stack);
   int getField(int id);
   void setField(int id, int value);
   int getFieldCount();
   void clear();
   String getName();
   boolean hasCustomName();
}
