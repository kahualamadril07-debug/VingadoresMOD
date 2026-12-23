package com.fiskmods.heroes.common.container;

import java.util.function.Function;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerItem<T extends InventoryItem<T>> extends ContainerBasic {
   public final T inventory;

   public ContainerItem(InventoryPlayer inventoryPlayer, final T inventoryItem, int offset, Function<Integer, int[]> slotPos) {
      super(inventoryPlayer.player.worldObj);
      this.inventory = inventoryItem;

      for (int i = 0; i < inventoryItem.getSizeInventory(); i++) {
         int[] pos = slotPos.apply(i);
         this.addSlotToContainer(new Slot(inventoryItem, i, pos[0], pos[1]) {
            public boolean isItemValid(ItemStack stack) {
               return inventoryItem.isItemValid(stack);
            }
         });
      }

      this.addPlayerInventory(inventoryPlayer, offset);
   }

   @Override
   public Slot makeInventorySlot(InventoryPlayer inventoryPlayer, int index, int x, int y) {
      return this.inventory.containerItem == null && index == this.inventory.itemSlot ? new Slot(inventoryPlayer, index, x, y) {
         public boolean canTakeStack(Player player) {
            return false;
         }
      } : super.makeInventorySlot(inventoryPlayer, index, x, y);
   }

   @Override
   public boolean canInteractWith(Player player) {
      return this.inventory.isUseableByPlayer(player);
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (this.inventory.factory.matches(stack)) {
            return null;
         }

         if (slotId < this.inventory.getSizeInventory()) {
            if (!this.mergeItemStack(stack1, this.inventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else {
            if (!this.inventory.isItemValid(stack1)) {
               return null;
            }

            if (!this.mergeItemStack(stack1, 0, this.inventory.getSizeInventory(), false)) {
               return null;
            }
         }

         if (stack1.stackSize == 0) {
            slot.putStack(null);
         } else {
            slot.onSlotChanged();
         }

         if (stack1.stackSize == stack.stackSize) {
            return null;
         }

         slot.onPickupFromSlot(player, stack1);
      }

      return stack;
   }

   public static boolean isInstance(AbstractContainerMenu container, int slot) {
      return container instanceof ContainerItem && ((ContainerItem)container).inventory.itemSlot == slot;
   }
}
