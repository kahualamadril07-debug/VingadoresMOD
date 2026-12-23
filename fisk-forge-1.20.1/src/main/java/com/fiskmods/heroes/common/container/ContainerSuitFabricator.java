package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerSuitFabricator extends ContainerBasic<TileEntitySuitFabricator> {
   private int lastPrintTime;

   public ContainerSuitFabricator(InventoryPlayer inventory, TileEntitySuitFabricator tile) {
      super(tile);

      for (int i = 0; i < 10; i++) {
         this.addSlotToContainer(new Slot(tile, i, 53 + i % 5 * 18, 18 + i / 5 * 18));
      }

      this.addSlotToContainer(new Slot(tile, 10, 13, 66) {
         public int getSlotStackLimit() {
            return 1;
         }

         public boolean isItemValid(ItemStack stack) {
            return stack.getItem() == ModItems.suitDrive;
         }
      });
      this.addSlotToContainer(new Slot(tile, 11, 147, 18) {
         public int getSlotStackLimit() {
            return 64;
         }

         public boolean isItemValid(ItemStack stack) {
            return stack.getItem() == ModItems.suitCore;
         }
      });
      this.addPlayerInventory(inventory, 16);
   }

   public void onCraftGuiOpened(CraftingContainerListener icrafting) {
      super.onCraftGuiOpened(icrafting);
      icrafting.sendProgressBarUpdate(this, 0, this.tileentity.printTime);
   }

   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (Object crafter : this.crafters) {
         CraftingContainerListener icrafting = (CraftingContainerListener)crafter;
         if (this.lastPrintTime != this.tileentity.printTime) {
            icrafting.sendProgressBarUpdate(this, 0, this.tileentity.printTime);
         }
      }

      this.lastPrintTime = this.tileentity.printTime;
   }

   @SideOnly(Side.CLIENT)
   public void updateProgressBar(int key, int value) {
      if (key == 0) {
         this.tileentity.printTime = value;
      }
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      int INPUT_MIN = 0;
      int INPUT_MAX = 9;
      int MAX = 11;
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (slotId > MAX) {
            if (stack1.getItem() == ModItems.suitDrive) {
               if (!this.mergeItemStack(stack1, 10, 11, false)) {
                  return null;
               }
            } else if (stack1.getItem() == ModItems.suitCore) {
               if (!this.mergeItemStack(stack1, 11, 12, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 1 && slotId < MAX + 37) {
               if (!this.mergeItemStack(stack1, INPUT_MIN, INPUT_MAX + 1, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 28 && slotId < MAX + 37 && !this.mergeItemStack(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, false)) {
            return null;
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
}
