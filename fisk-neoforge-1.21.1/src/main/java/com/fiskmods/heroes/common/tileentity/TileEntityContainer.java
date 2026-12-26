// Port fiel de TileEntityContainer (1.7.10) — base com inventário (+ listeners/multi-tile) dos stands.
// NOTA (1.21.1): NBT via save/loadAdditional (formato fiel Items/LoadInventory); ItemStack null do
// 1.7 vira ItemStack.EMPTY; ctor com BlockEntityType explicito (padrao das tiles do port).
package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.util.SHTileHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityContainer extends BlockEntity implements Container {
   protected ItemStack[] inventory;
   private List<TileEntityContainer.ITileContainerListener> listeners;

   public TileEntityContainer(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
      this.inventory = new ItemStack[this.getSizeInventory()];
      for (int i = 0; i < this.inventory.length; i++) {
         this.inventory[i] = ItemStack.EMPTY;
      }
   }

   public abstract int getSizeInventory();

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
      stack.setCount(stack.getCount() - amount);
      if (stack.getCount() <= 0) {
         this.setItem(slot, ItemStack.EMPTY);
         return ItemStack.EMPTY;
      }

      return stack;
   }

   public ItemStack[] getItemStacks() {
      if (this.level != null) {
         TileEntityContainer base = SHTileHelper.getTileBase(this);
         if (base != this) {
            if (base != null) {
               return base.getItemStacks();
            }

            ItemStack[] empty = new ItemStack[this.getSizeInventory()];
            java.util.Arrays.fill(empty, ItemStack.EMPTY);
            return empty;
         }
      }

      return this.inventory;
   }

   public void setItemStacks(ItemStack[] stacks) {
      if (this.level != null) {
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

   @Override
   public int getContainerSize() {
      return this.getSizeInventory();
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack stack : this.getItemStacks()) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   // fiel: func_70301_a (getStackInSlot)
   public ItemStack getItemStack(int slot) {
      return this.getItemStacks()[slot];
   }

   @Override
   public ItemStack getItem(int slot) {
      return this.getItemStacks()[slot];
   }

   // fiel: func_70298_a (decStackSize)
   @Override
   public ItemStack removeItem(int slot, int amount) {
      if (!this.getItemStacks()[slot].isEmpty()) {
         ItemStack prev = this.getItemStacks()[slot];
         if (prev.getCount() <= amount) {
            this.getItemStacks()[slot] = ItemStack.EMPTY;
            this.notifyInventoryListeners(slot, ItemStack.EMPTY, prev);
            return prev;
         }

         ItemStack split = prev.split(amount);
         this.notifyInventoryListeners(amount, this.getItemStacks()[slot], split);
         return split;
      }

      return ItemStack.EMPTY;
   }

   // fiel: func_70304_b (removeStackFromSlot)
   @Override
   public ItemStack removeItemNoUpdate(int slot) {
      if (!this.getItemStacks()[slot].isEmpty()) {
         ItemStack stack = this.getItemStacks()[slot];
         this.getItemStacks()[slot] = ItemStack.EMPTY;
         return stack;
      }

      return ItemStack.EMPTY;
   }

   // fiel: func_70299_a (setInventorySlotContents)
   @Override
   public void setItem(int slot, ItemStack stack) {
      ItemStack prevStack = this.getItemStacks()[slot];
      this.getItemStacks()[slot] = stack;
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.notifyInventoryListeners(slot, stack, prevStack);
   }

   @Override
   public int getMaxStackSize() {
      return 64;
   }

   @Override
   public boolean stillValid(Player player) {
      return this.level != null
         && this.level.getBlockState(this.worldPosition).getBlock() == this.getBlockState().getBlock()
         && player.distanceToSqr(this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.5, this.worldPosition.getZ() + 0.5) <= 4096.0F;
   }

   @Override
   public void startOpen(Player player) {
   }

   @Override
   public void stopOpen(Player player) {
   }

   @Override
   protected void saveAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.saveAdditional(compound, registries);
      boolean flag = SHTileHelper.getTileBase(this) == this;
      compound.putBoolean("LoadInventory", flag);
      if (flag) {
         ListTag list = new ListTag();

         for (int i = 0; i < this.getItemStacks().length; i++) {
            if (!this.getItemStacks()[i].isEmpty()) {
               CompoundTag tag = new CompoundTag();
               tag.putByte("Slot", (byte)i);
               this.getItemStacks()[i].save(registries, tag);
               list.add(tag);
            }
         }

         compound.put("Items", list);
      }
   }

   @Override
   protected void loadAdditional(CompoundTag compound, net.minecraft.core.HolderLookup.Provider registries) {
      super.loadAdditional(compound, registries);
      if (!compound.contains("LoadInventory", 1) || compound.getBoolean("LoadInventory")) {
         ListTag list = compound.getList("Items", 10);
         this.setItemStacks(new ItemStack[this.getSizeInventory()]);
         java.util.Arrays.fill(this.inventory, ItemStack.EMPTY);

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            byte slot = tag.getByte("Slot");
            if (slot >= 0 && slot < this.getItemStacks().length) {
               this.getItemStacks()[slot] = ItemStack.parseOptional(registries, tag);
            }
         }
      }
   }

   @Override
   public void clearContent() {
      ItemStack[] stacks = this.getItemStacks();
      for (int i = 0; i < stacks.length; i++) {
         ItemStack prev = stacks[i];
         stacks[i] = ItemStack.EMPTY;
         this.notifyInventoryListeners(i, ItemStack.EMPTY, prev);
      }
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return true;
   }

   public interface ITileContainerListener {
      void onInventoryChanged(TileEntityContainer var1, int var2, ItemStack var3, ItemStack var4);
   }
}
