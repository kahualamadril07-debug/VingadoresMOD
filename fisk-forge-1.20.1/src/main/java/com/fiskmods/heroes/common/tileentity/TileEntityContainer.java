package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.util.SHTileHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public abstract class TileEntityContainer extends TileEntitySH implements Container {
   protected ItemStack[] inventory = new ItemStack[this.getSizeInventory()];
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
      if ((stack.stackSize -= amount) <= 0) {
         this.setInventorySlotContents(slot, null);
         return null;
      } else {
         return stack;
      }
   }

   public ItemStack[] getItemStacks() {
      if (this.hasWorldObj()) {
         TileEntityContainer base = SHTileHelper.getTileBase(this);
         if (base != this) {
            if (base != null) {
               return base.getItemStacks();
            }

            return new ItemStack[this.getSizeInventory()];
         }
      }

      return this.inventory;
   }

   public void setItemStacks(ItemStack[] stacks) {
      if (this.hasWorldObj()) {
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

   public ItemStack getStackInSlot(int slot) {
      return this.getItemStacks()[slot];
   }

   public ItemStack decrStackSize(int slot, int amount) {
      if (this.getItemStacks()[slot] != null) {
         if (this.getItemStacks()[slot].stackSize <= amount) {
            ItemStack prev = this.getItemStacks()[slot];
            this.getItemStacks()[slot] = null;
            this.notifyInventoryListeners(slot, null, prev);
            return prev;
         }

         ItemStack prev = this.getItemStacks()[slot].splitStack(amount);
         if (this.getItemStacks()[slot].stackSize == 0) {
            this.getItemStacks()[slot] = null;
         }

         this.notifyInventoryListeners(amount, this.getItemStacks()[slot], prev);
         return prev;
      } else {
         return null;
      }
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      if (this.getItemStacks()[slot] != null) {
         ItemStack stack = this.getItemStacks()[slot];
         this.getItemStacks()[slot] = null;
         return stack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      ItemStack prevStack = this.getItemStacks()[slot];
      this.getItemStacks()[slot] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }

      this.notifyInventoryListeners(slot, stack, prevStack);
   }

   public boolean isCustomInventoryName() {
      return false;
   }

   @Override
   public void readCustomNBT(CompoundTag compound) {
      if (!compound.hasKey("LoadInventory", 1) || compound.getBoolean("LoadInventory")) {
         ListTag nbttaglist = compound.getTagList("Items", 10);
         this.setItemStacks(new ItemStack[this.getSizeInventory()]);

         for (int i = 0; i < nbttaglist.tagCount(); i++) {
            CompoundTag nbttagcompound1 = nbttaglist.getCompoundTagAt(i);
            byte slot = nbttagcompound1.getByte("Slot");
            if (slot >= 0 && slot < this.getItemStacks().length) {
               this.getItemStacks()[slot] = ItemStack.loadItemStackFromNBT(nbttagcompound1);
            }
         }
      }
   }

   @Override
   public void writeCustomNBT(CompoundTag compound) {
      boolean flag = SHTileHelper.getTileBase(this) == this;
      compound.setBoolean("LoadInventory", flag);
      if (flag) {
         ListTag nbttaglist = new ListTag();

         for (int i = 0; i < this.getItemStacks().length; i++) {
            if (this.getItemStacks()[i] != null) {
               CompoundTag nbttagcompound1 = new CompoundTag();
               nbttagcompound1.setByte("Slot", (byte)i);
               this.getItemStacks()[i].writeToNBT(nbttagcompound1);
               nbttaglist.appendTag(nbttagcompound1);
            }
         }

         compound.setTag("Items", nbttaglist);
      }
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean isUseableByPlayer(Player player) {
      return this.worldObj.getBlock(this.xCoord, this.yCoord, this.zCoord) == this.getBlockType()
         && player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openChest() {
   }

   public void closeChest() {
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return true;
   }

   public interface ITileContainerListener {
      void onInventoryChanged(TileEntityContainer var1, int var2, ItemStack var3, ItemStack var4);
   }
}
