package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ContainerBulletPress extends ContainerBasic<TileEntityBulletPress> {
   public static final int OUTPUT = 0;
   public CraftingContainer craftMatrix = new CraftingContainer(this, 1, 3);
   public Container craftResult = new InventoryCraftResult();

   public ContainerBulletPress(Inventory inventoryPlayer, TileEntityBulletPress tile) {
      super(tile);
      this.addSlotToContainer(new SlotBulletPress(tile, inventoryPlayer.player, this.craftMatrix, this.craftResult, 0, 112, 22));

      for (int i = 0; i < 3; i++) {
         this.addSlotToContainer(new Slot(this.craftMatrix, i, 52, 18 + i * 18));
      }

      this.addPlayerInventory(inventoryPlayer, 2);
      this.onCraftMatrixChanged(this.craftMatrix);
   }

   public void onCraftMatrixChanged(Container inventory) {
      Bullet bullet = Bullet.fromCrafting(this.craftMatrix);
      ItemStack stack = null;
      if (bullet != null && bullet.getPropellant().power <= bullet.getCasing().tolerance) {
         stack = bullet.create(8);
      }

      this.craftResult.setInventorySlotContents(0, stack);
   }

   public void onContainerClosed(Player player) {
      super.onContainerClosed(player);
      if (!this.level.isClientSide) {
         for (int i = 0; i < this.craftMatrix.getSizeInventory(); i++) {
            ItemStack stack = this.craftMatrix.getStackInSlotOnClosing(i);
            if (stack != null) {
               player.dropPlayerItemWithRandomChoice(stack, false);
            }
         }
      }
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         int MAX = 3;
         if (slotId == 0) {
            if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.onSlotChange(stack1, stack);
         } else if (slotId > MAX) {
            Item item = stack1.getItem();
            if ((!BulletTip.REGISTRY.getItems().contains(item) || !this.mergeItemStack(stack1, 1, 2, false))
               && (!BulletCasing.REGISTRY.getItems().contains(item) || !this.mergeItemStack(stack1, 2, 3, false))
               && (!BulletPropellant.REGISTRY.getItems().contains(item) || !this.mergeItemStack(stack1, 3, 4, false))) {
               return null;
            }
         } else if (!this.mergeItemStack(stack1, MAX + 1, MAX + 37, false)) {
            return null;
         }

         if (stack1.stackSize == 0) {
            slot.putStack((ItemStack)null);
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

   public boolean func_94530_a(ItemStack stack, Slot slot) {
      return slot.inventory != this.craftResult && super.func_94530_a(stack, slot);
   }
}
