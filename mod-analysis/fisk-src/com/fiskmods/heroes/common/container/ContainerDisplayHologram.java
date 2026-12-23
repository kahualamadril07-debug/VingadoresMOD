package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerDisplayHologram extends ContainerBasic<TileEntityDisplayHologram> {
   private boolean firstUpdate;

   public ContainerDisplayHologram(InventoryPlayer inventoryPlayer, TileEntityDisplayHologram tile) {
      super(tile);

      for (int i = 0; i < 4; i++) {
         this.func_75146_a(new SlotArmor(tile, i, i, 71, 18 + i * 18, tile.fakePlayer));
      }

      for (int i = 0; i < 4; i++) {
         this.func_75146_a(new SlotArmor(inventoryPlayer, i, inventoryPlayer.func_70302_i_() - 1 - i, 152, 18 + i * 18, inventoryPlayer.field_70458_d));
      }

      this.func_75146_a(new Slot(tile, 4, 46, 36));
      this.func_75146_a(
         new SlotSpecial(tile, 5, 46, 18, t -> t.func_77973_b() instanceof IEquipmentItem && ((IEquipmentItem)t.func_77973_b()).canEquip(t, tile))
      );
      this.addPlayerInventory(inventoryPlayer, 10);
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      int HELMET1 = 0;
      int BOOTS1 = 3;
      int HELMET2 = 4;
      int BOOTS2 = 7;
      int HAND = 8;
      int BACK = 9;
      int MAX = BACK;
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (slotId == BACK || slotId == HAND) {
            if (!this.func_75135_a(stack1, MAX + 28, MAX + 37, false) && !this.func_75135_a(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (slotId <= MAX) {
            if ((slotId < HELMET1 || slotId > BOOTS1 || !this.mergeItemStack(stack1, HELMET2, BOOTS2 + 1, false, true))
               && (slotId < HELMET2 || slotId > BOOTS2 || !this.mergeItemStack(stack1, HELMET1, BOOTS1 + 1, false, true))
               && !this.func_75135_a(stack1, MAX + 1, MAX + 37, false)) {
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
                  if (stack1.func_77973_b() == equipment.func_77973_b()
                     && (equipment.func_77984_f() || stack1.func_77960_j() == equipment.func_77960_j())
                     && this.func_75135_a(stack1, HAND, HAND + 1, false)) {
                     flag = false;
                     break;
                  }
               }
            }

            if (flag) {
               if (slotId >= MAX + 28 && slotId < MAX + 37) {
                  if (!this.func_75135_a(stack1, MAX + 1, MAX + 28, false)) {
                     return null;
                  }
               } else if (!this.func_75135_a(stack1, MAX + 28, MAX + 37, false)) {
                  return null;
               }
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

   public void func_75142_b() {
      if (!this.firstUpdate) {
         this.firstUpdate = true;
         super.func_75142_b();
      } else {
         for (int i = 0; i < this.field_75151_b.size() && i <= 9; i++) {
            ItemStack stack = ((Slot)this.field_75151_b.get(i)).func_75211_c();
            ItemStack stack1 = (ItemStack)this.field_75153_a.get(i);
            if (!ItemStack.func_77989_b(stack1, stack)) {
               for (int var4 = 0; var4 <= 5; var4++) {
                  this.tileentity.getTransitionInventory()[var4] = (ItemStack)this.field_75153_a.get(var4 + 4);
               }

               this.tileentity.updateMarkers |= 2;
               this.tileentity.func_70296_d();
               break;
            }
         }

         super.func_75142_b();
      }
   }
}
