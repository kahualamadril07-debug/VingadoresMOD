package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerDisplayStand extends ContainerBasic<TileEntityDisplayStand> {
   public ContainerDisplayStand(InventoryPlayer inventoryPlayer, TileEntityDisplayStand tile) {
      super(tile);

      for (int i = 0; i < 4; i++) {
         this.addSlotToContainer(new SlotArmor(tile, i, i, 71, 18 + i * 18, tile.fakePlayer));
      }

      for (int i = 0; i < 4; i++) {
         this.addSlotToContainer(new SlotArmor(inventoryPlayer, i, inventoryPlayer.getSizeInventory() - 1 - i, 152, 18 + i * 18, inventoryPlayer.player));
      }

      this.addSlotToContainer(
         new SlotSpecial(tile, 4, 46, 18, t -> t.getItem() instanceof IEquipmentItem && ((IEquipmentItem)t.getItem()).canEquip(t, tile))
      );
      this.addSlotToContainer(new SlotSpecial(tile, 5, 16, 18, t -> t.getItem() == ModItems.displayCase));
      this.addSlotToContainer(new Slot(tile, 6, 46, 36));
      this.addPlayerInventory(inventoryPlayer, 10);
   }

   public ItemStack transferStackInSlot(Player player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.inventorySlots.get(slotId);
      int HELMET1 = 0;
      int BOOTS2 = 7;
      int BACK = 8;
      int CASING = 9;
      int HAND = 10;
      int MAX = HAND;
      if (slot != null && slot.getHasStack()) {
         ItemStack stack1 = slot.getStack();
         stack = stack1.copy();
         if (slotId == BACK || slotId == HAND) {
            if (!this.mergeItemStack(stack1, MAX + 28, MAX + 37, false) && !this.mergeItemStack(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (slotId > MAX) {
            boolean flag = true;

            for (int i = 0; i <= CASING; i++) {
               Slot slot1 = (Slot)this.inventorySlots.get(i);
               if (slot1 != null && slot1.isItemValid(stack1) && this.mergeItemStack(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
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
         } else if (slotId >= HELMET1 && slotId <= BOOTS2) {
            boolean flag = true;

            for (int i = 0; i <= CASING; i++) {
               Slot slot1 = (Slot)this.inventorySlots.get(i);
               if (slot1 != null && slot1.isItemValid(stack1) && this.mergeItemStack(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
            }

            if (flag && !this.mergeItemStack(stack1, MAX + 1, MAX + 37, false)) {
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

   public void detectAndSendChanges() {
      for (int i = 0; i < this.inventorySlots.size(); i++) {
         ItemStack stack = ((Slot)this.inventorySlots.get(i)).getStack();
         ItemStack stack1 = (ItemStack)this.inventoryItemStacks.get(i);
         if (!ItemStack.areItemStacksEqual(stack1, stack)) {
            this.tileentity.markDirty();
            break;
         }
      }

      super.detectAndSendChanges();
   }
}
