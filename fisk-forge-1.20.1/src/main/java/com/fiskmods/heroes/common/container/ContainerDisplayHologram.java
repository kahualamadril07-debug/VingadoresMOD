package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerDisplayHologram extends ContainerBasic<TileEntityDisplayHologram> {
   private boolean firstUpdate;

   public ContainerDisplayHologram(InventoryPlayer inventoryPlayer, TileEntityDisplayHologram tile) {
      super(tile);

      for (int i = 0; i < 4; i++) {
         this.addSlotToContainer(new SlotArmor(tile, i, i, 71, 18 + i * 18, tile.fakePlayer));
      }

      for (int i = 0; i < 4; i++) {
         this.addSlotToContainer(new SlotArmor(inventoryPlayer, i, inventoryPlayer.getSizeInventory() - 1 - i, 152, 18 + i * 18, inventoryPlayer.player));
      }

      this.addSlotToContainer(new Slot(tile, 4, 46, 36));
      this.addSlotToContainer(
         new SlotSpecial(tile, 5, 46, 18, t -> t.getItem() instanceof IEquipmentItem && ((IEquipmentItem)t.getItem()).canEquip(t, tile))
      );
      this.addPlayerInventory(inventoryPlayer, 10);
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      int HELMET1 = 0;
      int BOOTS1 = 3;
      int HELMET2 = 4;
      int BOOTS2 = 7;
      int HAND = 8;
      int BACK = 9;
      int MAX = BACK;
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (slotId == BACK || slotId == HAND) {
            if (!this.mergeItemStack(stack1, MAX + 28, MAX + 37, false) && !this.mergeItemStack(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (slotId <= MAX) {
            if ((slotId < HELMET1 || slotId > BOOTS1 || !this.mergeItemStack(stack1, HELMET2, BOOTS2 + 1, false, true))
               && (slotId < HELMET2 || slotId > BOOTS2 || !this.mergeItemStack(stack1, HELMET1, BOOTS1 + 1, false, true))
               && !this.mergeItemStack(stack1, MAX + 1, MAX + 37, false)) {
               return null;
            }
         } else {
            boolean flag = true;
            if (this.mergeItemStack(stack1, HELMET1, BOOTS2 + 1, false, true) || this.mergeItemStack(stack1, BACK, BACK + 1, false, true)) {
               flag = false;
            }

            if (flag && this.tileentity.fakePlayer != null && HeroTracker.has(this.tileentity.fakePlayer)) {
               Hero hero = HeroTracker.get(this.tileentity.fakePlayer);

               for (ItemStack equipment : hero.getEquipmentStacks()) {
                  if (stack1.getItem() == equipment.getItem()
                     && (equipment.isItemStackDamageable() || stack1.getMetadata() == equipment.getMetadata())
                     && this.mergeItemStack(stack1, HAND, HAND + 1, false)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               if (slotId >= MAX + 28 && slotId < MAX + 37) {
                  if (!this.mergeItemStack(stack1, MAX + 1, MAX + 28, false)) {
                     return null;
                  }
               } else if (!this.mergeItemStack(stack1, MAX + 28, MAX + 37, false)) {
                  return null;
               }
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

   public void detectAndSendChanges() {
      if (!this.firstUpdate) {
         this.firstUpdate = true;
         super.detectAndSendChanges();
      } else {
         for (int i = 0; i < this.inventorySlots.size() && i <= 9; i++) {
            ItemStack stack = ((Slot)this.inventorySlots.get(i)).getStack();
            ItemStack stack1 = (ItemStack)this.inventoryItemStacks.get(i);
            if (!ItemStack.areItemStacksEqual(stack1, stack)) {
               for (int var4 = 0; var4 <= 5; var4++) {
                  this.tileentity.getTransitionInventory()[var4] = (ItemStack)this.inventoryItemStacks.get(var4 + 4);
               }

               this.tileentity.updateMarkers |= 2;
               this.tileentity.markDirty();
               break;
            }
         }

         super.detectAndSendChanges();
      }
   }
}
