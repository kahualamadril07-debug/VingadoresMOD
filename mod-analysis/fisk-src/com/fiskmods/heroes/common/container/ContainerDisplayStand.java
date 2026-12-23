package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.IEquipmentItem;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerDisplayStand extends ContainerBasic<TileEntityDisplayStand> {
   public ContainerDisplayStand(InventoryPlayer inventoryPlayer, TileEntityDisplayStand tile) {
      super(tile);

      for (int i = 0; i < 4; i++) {
         this.func_75146_a(new SlotArmor(tile, i, i, 71, 18 + i * 18, tile.fakePlayer));
      }

      for (int i = 0; i < 4; i++) {
         this.func_75146_a(new SlotArmor(inventoryPlayer, i, inventoryPlayer.func_70302_i_() - 1 - i, 152, 18 + i * 18, inventoryPlayer.field_70458_d));
      }

      this.func_75146_a(
         new SlotSpecial(tile, 4, 46, 18, t -> t.func_77973_b() instanceof IEquipmentItem && ((IEquipmentItem)t.func_77973_b()).canEquip(t, tile))
      );
      this.func_75146_a(new SlotSpecial(tile, 5, 16, 18, t -> t.func_77973_b() == ModItems.displayCase));
      this.func_75146_a(new Slot(tile, 6, 46, 36));
      this.addPlayerInventory(inventoryPlayer, 10);
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      int HELMET1 = 0;
      int BOOTS2 = 7;
      int BACK = 8;
      int CASING = 9;
      int HAND = 10;
      int MAX = HAND;
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         if (slotId == BACK || slotId == HAND) {
            if (!this.func_75135_a(stack1, MAX + 28, MAX + 37, false) && !this.func_75135_a(stack1, MAX + 1, MAX + 28, false)) {
               return null;
            }
         } else if (slotId > MAX) {
            boolean flag = true;

            for (int i = 0; i <= CASING; i++) {
               Slot slot1 = (Slot)this.field_75151_b.get(i);
               if (slot1 != null && slot1.func_75214_a(stack1) && this.func_75135_a(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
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
         } else if (slotId >= HELMET1 && slotId <= BOOTS2) {
            boolean flag = true;

            for (int i = 0; i <= CASING; i++) {
               Slot slot1 = (Slot)this.field_75151_b.get(i);
               if (slot1 != null && slot1.func_75214_a(stack1) && this.func_75135_a(stack1, i, i + 1, false)) {
                  flag = false;
                  break;
               }
            }

            if (flag && !this.func_75135_a(stack1, MAX + 1, MAX + 37, false)) {
               return null;
            }
         } else if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, false)) {
            return null;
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
      for (int i = 0; i < this.field_75151_b.size(); i++) {
         ItemStack stack = ((Slot)this.field_75151_b.get(i)).func_75211_c();
         ItemStack stack1 = (ItemStack)this.field_75153_a.get(i);
         if (!ItemStack.func_77989_b(stack1, stack)) {
            this.tileentity.func_70296_d();
            break;
         }
      }

      super.func_75142_b();
   }
}
