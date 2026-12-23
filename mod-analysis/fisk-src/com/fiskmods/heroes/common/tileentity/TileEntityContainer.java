package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.util.SHTileHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public abstract class TileEntityContainer extends TileEntitySH implements IInventory {
   protected ItemStack[] inventory = new ItemStack[this.func_70302_i_()];
   private List<TileEntityContainer.ITileContainerListener> listeners;

   public TileEntityContainer() {
   }

   public void addListener(TileEntityContainer.ITileContainerListener listener) {
      if (this.listeners == null) {
         this.listeners = new ArrayList<>();
      }

      this.listeners.add(listener);
   }

   public void removeListener(TileEntityContainer.ITileContainerListener listener) {
      this.listeners.remove(listener);
   }

   public void notifyInventoryListeners(int index, ItemStack stack, ItemStack prevStack) {
      if (this.listeners != null) {
         this.listeners.forEach(t -> t.onInventoryChanged(this, index, stack, prevStack));
      }
   }

   public ItemStack shrink(ItemStack stack, int slot, int amount) {
      if ((stack.field_77994_a -= amount) <= 0) {
         this.func_70299_a(slot, null);
         return null;
      } else {
         return stack;
      }
   }

   public ItemStack[] getItemStacks() {
      if (this.func_145830_o()) {
         TileEntityContainer base = SHTileHelper.getTileBase(this);
         if (base != this) {
            if (base != null) {
               return base.getItemStacks();
            }

            return new ItemStack[this.func_70302_i_()];
         }
      }

      return this.inventory;
   }

   public void setItemStacks(ItemStack[] stacks) {
      if (this.func_145830_o()) {
         TileEntityContainer base = SHTileHelper.getTileBase(this);
         if (base != this) {
            if (base != null) {
               base.setItemStacks(stacks);
            }

            return;
         }
      }

      this.inventory = stacks;
   }

   public ItemStack func_70301_a(int slot) {
      return this.getItemStacks()[slot];
   }

   public ItemStack func_70298_a(int slot, int amount) {
      if (this.getItemStacks()[slot] != null) {
         if (this.getItemStacks()[slot].field_77994_a <= amount) {
            ItemStack prev = this.getItemStacks()[slot];
            this.getItemStacks()[slot] = null;
            this.notifyInventoryListeners(slot, null, prev);
            return prev;
         }

         ItemStack prev = this.getItemStacks()[slot].func_77979_a(amount);
         if (this.getItemStacks()[slot].field_77994_a == 0) {
            this.getItemStacks()[slot] = null;
         }

         this.notifyInventoryListeners(amount, this.getItemStacks()[slot], prev);
         return prev;
      } else {
         return null;
      }
   }

   public ItemStack func_70304_b(int slot) {
      if (this.getItemStacks()[slot] != null) {
         ItemStack stack = this.getItemStacks()[slot];
         this.getItemStacks()[slot] = null;
         return stack;
      } else {
         return null;
      }
   }

   public void func_70299_a(int slot, ItemStack stack) {
      ItemStack prevStack = this.getItemStacks()[slot];
      this.getItemStacks()[slot] = stack;
      if (stack != null && stack.field_77994_a > this.func_70297_j_()) {
         stack.field_77994_a = this.func_70297_j_();
      }

      this.notifyInventoryListeners(slot, stack, prevStack);
   }

   public boolean func_145818_k_() {
      return false;
   }

   @Override
   public void readCustomNBT(NBTTagCompound compound) {
      if (!compound.func_150297_b("LoadInventory", 1) || compound.func_74767_n("LoadInventory")) {
         NBTTagList nbttaglist = compound.func_150295_c("Items", 10);
         this.setItemStacks(new ItemStack[this.func_70302_i_()]);

         for (int i = 0; i < nbttaglist.func_74745_c(); i++) {
            NBTTagCompound nbttagcompound1 = nbttaglist.func_150305_b(i);
            byte slot = nbttagcompound1.func_74771_c("Slot");
            if (slot >= 0 && slot < this.getItemStacks().length) {
               this.getItemStacks()[slot] = ItemStack.func_77949_a(nbttagcompound1);
            }
         }
      }
   }

   @Override
   public void writeCustomNBT(NBTTagCompound compound) {
      boolean flag = SHTileHelper.getTileBase(this) == this;
      compound.func_74757_a("LoadInventory", flag);
      if (flag) {
         NBTTagList nbttaglist = new NBTTagList();

         for (int i = 0; i < this.getItemStacks().length; i++) {
            if (this.getItemStacks()[i] != null) {
               NBTTagCompound nbttagcompound1 = new NBTTagCompound();
               nbttagcompound1.func_74774_a("Slot", (byte)i);
               this.getItemStacks()[i].func_77955_b(nbttagcompound1);
               nbttaglist.func_74742_a(nbttagcompound1);
            }
         }

         compound.func_74782_a("Items", nbttaglist);
      }
   }

   public int func_70297_j_() {
      return 64;
   }

   public boolean func_70300_a(EntityPlayer player) {
      return this.field_145850_b.func_147439_a(this.field_145851_c, this.field_145848_d, this.field_145849_e) == this.func_145838_q()
         && player.func_70092_e(this.field_145851_c + 0.5, this.field_145848_d + 0.5, this.field_145849_e + 0.5) <= 64.0;
   }

   public void func_70295_k_() {
   }

   public void func_70305_f() {
   }

   public boolean func_94041_b(int slot, ItemStack stack) {
      return true;
   }

   public interface ITileContainerListener {
      void onInventoryChanged(TileEntityContainer var1, int var2, ItemStack var3, ItemStack var4);
   }
}
