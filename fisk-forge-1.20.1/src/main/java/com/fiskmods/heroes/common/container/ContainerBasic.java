package com.fiskmods.heroes.common.container;

import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.TileEntity;
import net.minecraft.world.level.level.Level;

public class ContainerBasic<T extends BlockEntity> extends AbstractContainerMenu {
   protected final T tileentity;
   protected final Level worldObj;

   public ContainerBasic(T tile) {
      this.tileentity = tile;
      this.worldObj = tile != null ? tile.getWorld() : null;
   }

   public ContainerBasic(Level world) {
      this.tileentity = null;
      this.worldObj = world;
   }

   public void addPlayerInventory(InventoryPlayer inventoryPlayer, int yOffset) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(this.makeInventorySlot(inventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + yOffset + i * 18));
         }
      }

      for (int var5 = 0; var5 < 9; var5++) {
         this.addSlotToContainer(this.makeInventorySlot(inventoryPlayer, var5, 8 + var5 * 18, 142 + yOffset));
      }
   }

   public Slot makeInventorySlot(InventoryPlayer inventoryPlayer, int index, int x, int y) {
      return new Slot(inventoryPlayer, index, x, y);
   }

   public boolean canInteractWith(Player player) {
      if (this.tileentity != null) {
         return this.tileentity instanceof Container
            ? ((Container)this.tileentity).isUseableByPlayer(player)
            : player.getDistanceSq(this.tileentity.xCoord + 0.5, this.tileentity.yCoord + 0.5, this.tileentity.zCoord + 0.5) <= 64.0;
      } else {
         return true;
      }
   }

   protected boolean mergeItemStack(ItemStack stackToMove, int fromId, int toId, boolean descending) {
      return this.mergeItemStack(stackToMove, fromId, toId, descending, false);
   }

   protected boolean mergeItemStack(ItemStack stackToMove, int fromId, int toId, boolean descending, boolean check) {
      boolean success = false;
      int id = fromId;
      if (descending) {
         id = toId - 1;
      }

      if (stackToMove.isStackable()) {
         while (stackToMove.stackSize > 0 && (!descending && id < toId || descending && id >= fromId)) {
            Slot slot = (Slot)this.inventorySlots.get(id);
            ItemStack dstStack = slot.getStack();
            if ((!check || slot.isItemValid(stackToMove))
               && dstStack != null
               && dstStack.getItem() == stackToMove.getItem()
               && (!stackToMove.getHasSubtypes() || stackToMove.getMetadata() == dstStack.getMetadata())
               && ItemStack.areItemStackTagsEqual(stackToMove, dstStack)) {
               int maxStackSize = Math.min(slot.inventory.getInventoryStackLimit(), Math.min(dstStack.getMaxStackSize(), slot.getSlotStackLimit()));
               int combinedStackSize = dstStack.stackSize + stackToMove.stackSize;
               if (combinedStackSize <= maxStackSize) {
                  stackToMove.stackSize = 0;
                  dstStack.stackSize = combinedStackSize;
                  slot.onSlotChanged();
                  success = true;
               } else if (dstStack.stackSize < maxStackSize) {
                  stackToMove.stackSize = stackToMove.stackSize - (maxStackSize - dstStack.stackSize);
                  dstStack.stackSize = maxStackSize;
                  slot.onSlotChanged();
                  success = true;
               }
            }

            if (descending) {
               id--;
            } else {
               id++;
            }
         }
      }

      if (stackToMove.stackSize > 0) {
         if (descending) {
            id = toId - 1;
         } else {
            id = fromId;
         }

         while (!descending && id < toId || descending && id >= fromId) {
            Slot slot = (Slot)this.inventorySlots.get(id);
            ItemStack dstStack = slot.getStack();
            if ((!check || slot.isItemValid(stackToMove)) && dstStack == null) {
               int maxStackSize = Math.min(slot.inventory.getInventoryStackLimit(), Math.min(stackToMove.getMaxStackSize(), slot.getSlotStackLimit()));
               ItemStack stack1 = stackToMove.copy();
               stack1.stackSize = Math.min(maxStackSize, stack1.stackSize);
               slot.putStack(stack1);
               maxStackSize = Math.min(slot.inventory.getInventoryStackLimit(), Math.min(slot.getStack().getMaxStackSize(), slot.getSlotStackLimit()));
               stackToMove.stackSize = Math.max(stackToMove.stackSize - stack1.stackSize, 0);
               slot.onSlotChanged();
               success = true;
               break;
            }

            if (descending) {
               id--;
            } else {
               id++;
            }
         }
      }

      return success;
   }
}
