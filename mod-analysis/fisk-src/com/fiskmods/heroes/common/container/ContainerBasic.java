package com.fiskmods.heroes.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class ContainerBasic<T extends TileEntity> extends Container {
   protected final T tileentity;
   protected final World worldObj;

   public ContainerBasic(T tile) {
      this.tileentity = tile;
      this.worldObj = tile != null ? tile.func_145831_w() : null;
   }

   public ContainerBasic(World world) {
      this.tileentity = null;
      this.worldObj = world;
   }

   public void addPlayerInventory(InventoryPlayer inventoryPlayer, int yOffset) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.func_75146_a(this.makeInventorySlot(inventoryPlayer, j + i * 9 + 9, 8 + j * 18, 84 + yOffset + i * 18));
         }
      }

      for (int var5 = 0; var5 < 9; var5++) {
         this.func_75146_a(this.makeInventorySlot(inventoryPlayer, var5, 8 + var5 * 18, 142 + yOffset));
      }
   }

   public Slot makeInventorySlot(InventoryPlayer inventoryPlayer, int index, int x, int y) {
      return new Slot(inventoryPlayer, index, x, y);
   }

   public boolean func_75145_c(EntityPlayer player) {
      if (this.tileentity != null) {
         return this.tileentity instanceof IInventory
            ? ((IInventory)this.tileentity).func_70300_a(player)
            : player.func_70092_e(this.tileentity.field_145851_c + 0.5, this.tileentity.field_145848_d + 0.5, this.tileentity.field_145849_e + 0.5) <= 64.0;
      } else {
         return true;
      }
   }

   protected boolean func_75135_a(ItemStack stackToMove, int fromId, int toId, boolean descending) {
      return this.mergeItemStack(stackToMove, fromId, toId, descending, false);
   }

   protected boolean mergeItemStack(ItemStack stackToMove, int fromId, int toId, boolean descending, boolean check) {
      boolean success = false;
      int id = fromId;
      if (descending) {
         id = toId - 1;
      }

      if (stackToMove.func_77985_e()) {
         while (stackToMove.field_77994_a > 0 && (!descending && id < toId || descending && id >= fromId)) {
            Slot slot = (Slot)this.field_75151_b.get(id);
            ItemStack dstStack = slot.func_75211_c();
            if ((!check || slot.func_75214_a(stackToMove))
               && dstStack != null
               && dstStack.func_77973_b() == stackToMove.func_77973_b()
               && (!stackToMove.func_77981_g() || stackToMove.func_77960_j() == dstStack.func_77960_j())
               && ItemStack.func_77970_a(stackToMove, dstStack)) {
               int maxStackSize = Math.min(slot.field_75224_c.func_70297_j_(), Math.min(dstStack.func_77976_d(), slot.func_75219_a()));
               int combinedStackSize = dstStack.field_77994_a + stackToMove.field_77994_a;
               if (combinedStackSize <= maxStackSize) {
                  stackToMove.field_77994_a = 0;
                  dstStack.field_77994_a = combinedStackSize;
                  slot.func_75218_e();
                  success = true;
               } else if (dstStack.field_77994_a < maxStackSize) {
                  stackToMove.field_77994_a = stackToMove.field_77994_a - (maxStackSize - dstStack.field_77994_a);
                  dstStack.field_77994_a = maxStackSize;
                  slot.func_75218_e();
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

      if (stackToMove.field_77994_a > 0) {
         if (descending) {
            id = toId - 1;
         } else {
            id = fromId;
         }

         while (!descending && id < toId || descending && id >= fromId) {
            Slot slot = (Slot)this.field_75151_b.get(id);
            ItemStack dstStack = slot.func_75211_c();
            if ((!check || slot.func_75214_a(stackToMove)) && dstStack == null) {
               int maxStackSize = Math.min(slot.field_75224_c.func_70297_j_(), Math.min(stackToMove.func_77976_d(), slot.func_75219_a()));
               ItemStack stack1 = stackToMove.func_77946_l();
               stack1.field_77994_a = Math.min(maxStackSize, stack1.field_77994_a);
               slot.func_75215_d(stack1);
               maxStackSize = Math.min(slot.field_75224_c.func_70297_j_(), Math.min(slot.func_75211_c().func_77976_d(), slot.func_75219_a()));
               stackToMove.field_77994_a = Math.max(stackToMove.field_77994_a - stack1.field_77994_a, 0);
               slot.func_75218_e();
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
