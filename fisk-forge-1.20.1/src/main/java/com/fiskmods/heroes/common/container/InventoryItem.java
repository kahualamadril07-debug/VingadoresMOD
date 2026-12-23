package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.gui.components.inventory.GuiContainer;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.ReportedException;

public abstract class InventoryItem<T extends InventoryItem<T>> implements Container {
   public final Player thePlayer;
   public final ItemStack containerItem;
   public final int itemSlot;
   protected ItemStack[] stacks = new ItemStack[this.getSizeInventory()];
   InventoryItemFactory<T> factory;

   protected InventoryItem(Player player, ItemStack stack, int slot) {
      this.thePlayer = player;
      this.containerItem = stack;
      this.itemSlot = slot;
      stack = this.getContainerItem();
      if (stack != null) {
         if (!stack.hasTagCompound()) {
            stack.setTagCompound(new CompoundTag());
         }

         this.readFromNBT(stack.getTagCompound());
      }
   }

   public InventoryItem(Player player, ItemStack stack) {
      this(player, stack, -1);
   }

   public InventoryItem(Player player, int slot) {
      this(player, null, slot);
   }

   public AbstractContainerMenu createContainer(InventoryPlayer inventory) {
      return new ContainerItem<>(inventory, this, -33, i -> new int[]{44 + i * 18, 20});
   }

   @SideOnly(Side.CLIENT)
   public abstract GuiContainer createGui(InventoryPlayer var1);

   public InventoryItemFactory<T> getFactory() {
      return this.factory;
   }

   public ItemStack getContainerItem() {
      return this.containerItem == null ? FiskServerUtils.getStackInSlot(this.thePlayer, this.itemSlot) : this.containerItem;
   }

   public ItemStack getFirstItemStack() {
      for (ItemStack stack : this.stacks) {
         if (stack != null) {
            return stack;
         }
      }

      return null;
   }

   public int getFirstSlotID() {
      for (int i = 0; i < this.stacks.length; i++) {
         ItemStack stack = this.stacks[i];
         if (stack != null) {
            return i;
         }
      }

      return -1;
   }

   public boolean addItemStackToInventory(ItemStack stack) {
      if (this.addItemStackToInventoryTemp(stack)) {
         this.markDirty();
         return true;
      } else {
         return false;
      }
   }

   private boolean addItemStackToInventoryTemp(ItemStack stack) {
      if (stack != null && stack.stackSize != 0 && stack.getItem() != null) {
         try {
            if (stack.isItemDamaged()) {
               int slot = this.getFirstEmptyStack();
               if (slot >= 0) {
                  this.stacks[slot] = ItemStack.copyItemStack(stack);
                  this.stacks[slot].animationsToGo = 5;
                  stack.stackSize = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int stackSize;
               do {
                  stackSize = stack.stackSize;
                  stack.stackSize = this.storePartialItemStack(stack);
               } while (stack.stackSize > 0 && stack.stackSize < stackSize);

               return stack.stackSize < stackSize;
            }
         } catch (Throwable throwable) {
            CrashReport crash = CrashReport.makeCrashReport(throwable, "Adding item to quiver");
            CrashReportCategory category = crash.makeCategory("Item being added");
            category.addCrashSection("Item ID", Item.getIdFromItem(stack.getItem()));
            category.addCrashSection("Item data", stack.getMetadata());
            category.addCrashSectionCallable("Item name", () -> stack.getDisplayName());
            throw new ReportedException(crash);
         }
      } else {
         return false;
      }
   }

   public int getFirstEmptyStack() {
      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] == null) {
            return i;
         }
      }

      return -1;
   }

   private int storePartialItemStack(ItemStack stack) {
      Item item = stack.getItem();
      int toAdd = stack.stackSize;
      if (stack.getMaxStackSize() == 1) {
         int slot = this.getFirstEmptyStack();
         if (slot < 0) {
            return toAdd;
         }

         if (this.stacks[slot] == null) {
            this.stacks[slot] = ItemStack.copyItemStack(stack);
         }

         return 0;
      } else {
         int slot = this.storeItemStack(stack);
         if (slot < 0) {
            slot = this.getFirstEmptyStack();
         }

         if (slot < 0) {
            return toAdd;
         }

         if (this.stacks[slot] == null) {
            this.stacks[slot] = new ItemStack(item, 0, stack.getMetadata());
            if (stack.hasTagCompound()) {
               this.stacks[slot].setTagCompound((CompoundTag)stack.getTagCompound().copy());
            }
         }

         int i = toAdd;
         if (toAdd > this.stacks[slot].getMaxStackSize() - this.stacks[slot].stackSize) {
            i = this.stacks[slot].getMaxStackSize() - this.stacks[slot].stackSize;
         }

         if (i > this.getInventoryStackLimit() - this.stacks[slot].stackSize) {
            i = this.getInventoryStackLimit() - this.stacks[slot].stackSize;
         }

         if (i == 0) {
            return toAdd;
         }

         this.stacks[slot].stackSize += i;
         this.stacks[slot].animationsToGo = 5;
         return toAdd - i;
      }
   }

   private int storeItemStack(ItemStack stack) {
      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] != null
            && this.stacks[i].getItem() == stack.getItem()
            && this.stacks[i].isStackable()
            && this.stacks[i].stackSize < this.stacks[i].getMaxStackSize()
            && this.stacks[i].stackSize < this.getInventoryStackLimit()
            && (!this.stacks[i].getHasSubtypes() || this.stacks[i].getMetadata() == stack.getMetadata())
            && ItemStack.areItemStackTagsEqual(this.stacks[i], stack)) {
            return i;
         }
      }

      return -1;
   }

   public void readFromNBT(CompoundTag nbt) {
      ListTag slots = nbt.getTagList("Slots", 10);

      for (int i = 0; i < Math.min(slots.tagCount(), this.getSizeInventory()); i++) {
         CompoundTag tag = slots.getCompoundTagAt(i);
         this.stacks[tag.getByte("Slot")] = ItemStack.loadItemStackFromNBT(tag);
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      ListTag slots = new ListTag();

      for (int i = 0; i < this.getSizeInventory(); i++) {
         if (this.stacks[i] != null) {
            CompoundTag tag = this.stacks[i].writeToNBT(new CompoundTag());
            tag.setByte("Slot", (byte)i);
            slots.appendTag(tag);
         }
      }

      nbt.setTag("Slots", slots);
      return nbt;
   }

   public ItemStack getStackInSlot(int slot) {
      return this.stacks[slot];
   }

   public ItemStack decrStackSize(int slot, int amount) {
      ItemStack stack = this.getStackInSlot(slot);
      if (stack != null) {
         if (stack.stackSize > amount) {
            stack = stack.splitStack(amount);
            this.markDirty();
         } else {
            this.setInventorySlotContents(slot, null);
         }
      }

      return stack;
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      ItemStack stack = this.getStackInSlot(slot);
      this.setInventorySlotContents(slot, null);
      return stack;
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      this.stacks[slot] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   public boolean isCustomInventoryName() {
      return false;
   }

   public void markDirty() {
      ItemStack stack = this.getContainerItem();
      if (stack != null && !this.thePlayer.worldObj.isRemote) {
         this.writeToNBT(stack.getTagCompound());
      }
   }

   public boolean isUseableByPlayer(Player player) {
      if (this.containerItem == null && this.factory != null) {
         ItemStack stack = this.getContainerItem();
         return stack != null && this.factory.matches(stack);
      } else {
         return true;
      }
   }

   public void openChest() {
   }

   public void closeChest() {
   }

   public final boolean isItemValidForSlot(int slot, ItemStack stack) {
      return this.isItemValid(stack);
   }

   public abstract boolean isItemValid(ItemStack var1);
}
