package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.bullet.BulletCasing;
import com.fiskmods.heroes.common.bullet.BulletPropellant;
import com.fiskmods.heroes.common.bullet.BulletTip;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerBulletPress extends ContainerBasic<TileEntityBulletPress> {
   public static final int OUTPUT = 0;
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 1, 3);
   public IInventory craftResult = new InventoryCraftResult();

   public ContainerBulletPress(InventoryPlayer inventoryPlayer, TileEntityBulletPress tile) {
      super(tile);
      this.func_75146_a(new SlotBulletPress(tile, inventoryPlayer.field_70458_d, this.craftMatrix, this.craftResult, 0, 112, 22));

      for (int i = 0; i < 3; i++) {
         this.func_75146_a(new Slot(this.craftMatrix, i, 52, 18 + i * 18));
      }

      this.addPlayerInventory(inventoryPlayer, 2);
      this.func_75130_a(this.craftMatrix);
   }

   public void func_75130_a(IInventory inventory) {
      Bullet bullet = Bullet.fromCrafting(this.craftMatrix);
      ItemStack stack = null;
      if (bullet != null && bullet.getPropellant().power <= bullet.getCasing().tolerance) {
         stack = bullet.create(8);
      }

      this.craftResult.func_70299_a(0, stack);
   }

   public void func_75134_a(EntityPlayer player) {
      super.func_75134_a(player);
      if (!this.worldObj.field_72995_K) {
         for (int i = 0; i < this.craftMatrix.func_70302_i_(); i++) {
            ItemStack stack = this.craftMatrix.func_70304_b(i);
            if (stack != null) {
               player.func_71019_a(stack, false);
            }
         }
      }
   }

   public ItemStack func_82846_b(EntityPlayer player, int slotId) {
      ItemStack stack = null;
      Slot slot = (Slot)this.field_75151_b.get(slotId);
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack1 = slot.func_75211_c();
         stack = stack1.func_77946_l();
         int MAX = 3;
         if (slotId == 0) {
            if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, true)) {
               return null;
            }

            slot.func_75220_a(stack1, stack);
         } else if (slotId > MAX) {
            Item item = stack1.func_77973_b();
            if ((!BulletTip.REGISTRY.getItems().contains(item) || !this.func_75135_a(stack1, 1, 2, false))
               && (!BulletCasing.REGISTRY.getItems().contains(item) || !this.func_75135_a(stack1, 2, 3, false))
               && (!BulletPropellant.REGISTRY.getItems().contains(item) || !this.func_75135_a(stack1, 3, 4, false))) {
               return null;
            }
         } else if (!this.func_75135_a(stack1, MAX + 1, MAX + 37, false)) {
            return null;
         }

         if (stack1.field_77994_a == 0) {
            slot.func_75215_d((ItemStack)null);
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

   public boolean func_94530_a(ItemStack stack, Slot slot) {
      return slot.field_75224_c != this.craftResult && super.func_94530_a(stack, slot);
   }
}
