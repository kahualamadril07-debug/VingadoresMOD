package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerAlloySmeltery extends ContainerBasic<TileEntityAlloySmeltery> {
   public static final int INPUT1 = 0;
   public static final int INPUT2 = 1;
   public static final int OUTPUT = 2;
   public static final int FUEL = 3;
   private int lastFuelAmount;
   private int lastBurnTime;

   public ContainerAlloySmeltery(Inventory inventoryPlayer, TileEntityAlloySmeltery tile) {
      super(tile);
      this.addSlotToContainer(new Slot(tile, 0, 67, 19));
      this.addSlotToContainer(new Slot(tile, 1, 85, 19));
      this.addSlotToContainer(new SlotAlloyOutput(inventoryPlayer.player, tile, 2, 116, 34));
      this.addSlotToContainer(new ContainerAlloySmeltery.Fuel(tile, 3, 39, 39));
      this.addPlayerInventory(inventoryPlayer, -5);
   }

   public void onCraftGuiOpened(CraftingContainerListener icrafting) {
      super.onCraftGuiOpened(icrafting);
      icrafting.sendProgressBarUpdate(this, 0, this.tileentity.fuelAmount);
      icrafting.sendProgressBarUpdate(this, 1, this.tileentity.burnTime);
   }

   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (Object crafter : this.crafters) {
         CraftingContainerListener icrafting = (CraftingContainerListener)crafter;
         if (this.lastFuelAmount != this.tileentity.fuelAmount) {
            icrafting.sendProgressBarUpdate(this, 0, this.tileentity.fuelAmount);
         }

         if (this.lastBurnTime != this.tileentity.burnTime) {
            icrafting.sendProgressBarUpdate(this, 1, this.tileentity.burnTime);
         }
      }

      this.lastFuelAmount = this.tileentity.fuelAmount;
      this.lastBurnTime = this.tileentity.burnTime;
   }

   @SideOnly(Side.CLIENT)
   public void updateProgressBar(int key, int value) {
      if (key == 0) {
         this.tileentity.fuelAmount = value;
      }

      if (key == 1) {
         this.tileentity.burnTime = value;
      }
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      int MAX = 3;
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (slotId == 2) {
            if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.onSlotChange(stack1, stack);
         } else if (slotId > MAX) {
            if (stack1.getItem() == Items.blaze_powder) {
               if (!this.mergeItemStack(stack1, 3, 4, false)) {
                  return null;
               }
            } else if (slotId >= MAX + 1 && slotId < MAX + 37) {
               if (!this.mergeItemStack(stack1, 0, 2, false)) {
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

   class Fuel extends Slot {
      public Fuel(Container inventory, int index, int xPosition, int yPosition) {
         super(inventory, index, xPosition, yPosition);
      }

      public boolean isItemValid(ItemStack stack) {
         return stack.getItem() == Items.blaze_powder;
      }
   }
}
