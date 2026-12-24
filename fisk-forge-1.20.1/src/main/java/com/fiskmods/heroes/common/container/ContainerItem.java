package com.fiskmods.heroes.common.container;

import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerItem<T extends InventoryItem<T>> extends ContainerBasic {
   public final T inventory;

   public ContainerItem(Inventory inventoryPlayer, final T inventoryItem, int offset, Function<Integer, int[]> slotPos) {
      super(inventoryPlayer.player.level);
      this.inventory = inventoryItem;

      for (int i = 0; i < inventoryItem.getContainerSize(); i++) {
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
   public Slot makeInventorySlot(Inventory inventoryPlayer, int index, int x, int y) {
      return this.getInventory().containerItem == null && index == this.getInventory().itemSlot ? new Slot(inventoryPlayer, index, x, y) {
         public boolean canTakeStack(Player player) {
            return false;
         }
      } : super.makeInventorySlot(inventoryPlayer, index, x, y);
   }

   @Override
   public boolean canInteractWith(Player player) {
      return this.getInventory().stillValid(player);
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (this.getInventory().factory.matches(stack)) {
            return null;
         }

         if (slotId < this.getInventory().getContainerSize()) {
            if (!this.mergeItemStack(stack1, this.getInventory().getContainerSize(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else {
            if (!this.getInventory().isItemValid(stack1)) {
               return null;
            }

            if (!this.mergeItemStack(stack1, 0, this.getInventory().getContainerSize(), false)) {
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

   public static boolean isInstance(Container container, int slot) {
      return container instanceof ContainerItem && ((ContainerItem)container).getInventory().itemSlot == slot;
   }
}
