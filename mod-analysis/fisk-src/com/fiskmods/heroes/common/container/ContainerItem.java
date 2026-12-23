package com.fiskmods.heroes.common.container;

import java.util.function.Function;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerItem<T extends InventoryItem<T>> extends ContainerBasic {
   public final T inventory;

   public ContainerItem(InventoryPlayer inventoryPlayer, final T inventoryItem, int offset, Function<Integer, int[]> slotPos) {
      super(inventoryPlayer.field_70458_d.field_70170_p);
      this.inventory = inventoryItem;

      for (int i = 0; i < inventoryItem.func_70302_i_(); i++) {
         int[] pos = slotPos.apply(i);
         this.func_75146_a(new Slot(inventoryItem, i, pos[0], pos[1]) {
            public boolean func_75214_a(ItemStack stack) {
               return inventoryItem.isItemValid(stack);
            }
         });
      }

      this.addPlayerInventory(inventoryPlayer, offset);
   }

   @Override
   public Slot makeInventorySlot(InventoryPlayer inventoryPlayer, int index, int x, int y) {
      return this.inventory.containerItem == null && index == this.inventory.itemSlot ? new Slot(inventoryPlayer, index, x, y) {
         public boolean func_82869_a(EntityPlayer player) {
            return false;
         }
      } : super.makeInventorySlot(inventoryPlayer, index, x, y);
   }

   @Override
   public boolean func_75145_c(EntityPlayer player) {
      return this.inventory.func_70300_a(player);
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (this.inventory.factory.matches(stack)) {
            return null;
         }

         if (slotId < this.inventory.func_70302_i_()) {
            if (!this.func_75135_a(stack1, this.inventory.func_70302_i_(), this.field_75151_b.size(), true)) {
               return null;
            }
         } else {
            if (!this.inventory.isItemValid(stack1)) {
               return null;
            }

            if (!this.func_75135_a(stack1, 0, this.inventory.func_70302_i_(), false)) {
               return null;
            }
         }

         if (stack1.field_77994_a == 0) {
            slot.func_75215_d(null);
         } else {
            slot.func_75218_e();
         }

         if (stack1.field_77994_a == stack.field_77994_a) {
            return null;
         }

         slot.func_82870_a(player, stack1);
      }

      return stack;
   }

   public static boolean isInstance(Container container, int slot) {
      return container instanceof ContainerItem && ((ContainerItem)container).inventory.itemSlot == slot;
   }
}
