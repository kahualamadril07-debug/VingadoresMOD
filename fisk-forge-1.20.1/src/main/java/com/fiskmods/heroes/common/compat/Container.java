package com.fiskmods.heroes.common.compat;

/** Classe abstrata fiel de net.minecraft.inventory.Container (1.7.10) — Container do vanilla 1.20.1 e interface. */
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import java.util.ArrayList;
import java.util.List;

public abstract class Container {
   public List inventoryItemStacks = new ArrayList();
   public List inventorySlots = new ArrayList();
   public int windowId;

   public boolean canInteractWith(Player player) { return true; }
   public void addSlotListener(ContainerListener listener) { }
   public void removeSlotListener(ContainerListener listener) { }
   public void detectAndSendChanges() { }
   public boolean enchantItem(Player player, int id) { return false; }
   public Slot getSlotFromInventory(Object inventory, int slot) { return null; }
   public Slot getSlot(int id) { return null; }
   public ItemStack transferStackInSlot(Player player, int index) { return ItemStack.EMPTY; }
   public void onContainerClosed(Player player) { }
   public void onCraftMatrixChanged(Object inventory) { }
   public ItemStack slotClick(int slotId, int dragType, int clickType, Player player) { return ItemStack.EMPTY; }
   public boolean canMergeSlot(ItemStack stack, Slot slot) { return false; }
   public void clearContainer(Player player) { }
   public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) { return true; }
}
