package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.util.FiskServerUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ReportedException;

public abstract class InventoryItem<T extends InventoryItem<T>> implements IInventory {
   public final EntityPlayer thePlayer;
   public final ItemStack containerItem;
   public final int itemSlot;
   protected ItemStack[] stacks = new ItemStack[this.func_70302_i_()];
   InventoryItemFactory<T> factory;

   protected InventoryItem(EntityPlayer player, ItemStack stack, int slot) {
      this.thePlayer = player;
      this.containerItem = stack;
      this.itemSlot = slot;
      stack = this.getContainerItem();
      if (stack != null) {
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         this.readFromNBT(stack.func_77978_p());
      }
   }

   public InventoryItem(EntityPlayer player, ItemStack stack) {
      this(player, stack, -1);
   }

   public InventoryItem(EntityPlayer player, int slot) {
      this(player, null, slot);
   }

   public Container createContainer(InventoryPlayer inventory) {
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
         this.func_70296_d();
         return true;
      } else {
         return false;
      }
   }

   private boolean addItemStackToInventoryTemp(ItemStack stack) {
      if (stack != null && stack.field_77994_a != 0 && stack.func_77973_b() != null) {
         try {
            if (stack.func_77951_h()) {
               int slot = this.getFirstEmptyStack();
               if (slot >= 0) {
                  this.stacks[slot] = ItemStack.func_77944_b(stack);
                  this.stacks[slot].field_77992_b = 5;
                  stack.field_77994_a = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int stackSize;
               do {
                  stackSize = stack.field_77994_a;
                  stack.field_77994_a = this.storePartialItemStack(stack);
               } while (stack.field_77994_a > 0 && stack.field_77994_a < stackSize);

               return stack.field_77994_a < stackSize;
            }
         } catch (Throwable throwable) {
            CrashReport crash = CrashReport.func_85055_a(throwable, "Adding item to quiver");
            CrashReportCategory category = crash.func_85058_a("Item being added");
            category.func_71507_a("Item ID", Item.func_150891_b(stack.func_77973_b()));
            category.func_71507_a("Item data", stack.func_77960_j());
            category.func_71500_a("Item name", () -> stack.func_82833_r());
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
      Item item = stack.func_77973_b();
      int toAdd = stack.field_77994_a;
      if (stack.func_77976_d() == 1) {
         int slot = this.getFirstEmptyStack();
         if (slot < 0) {
            return toAdd;
         }

         if (this.stacks[slot] == null) {
            this.stacks[slot] = ItemStack.func_77944_b(stack);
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
            this.stacks[slot] = new ItemStack(item, 0, stack.func_77960_j());
            if (stack.func_77942_o()) {
               this.stacks[slot].func_77982_d((NBTTagCompound)stack.func_77978_p().func_74737_b());
            }
         }

         int i = toAdd;
         if (toAdd > this.stacks[slot].func_77976_d() - this.stacks[slot].field_77994_a) {
            i = this.stacks[slot].func_77976_d() - this.stacks[slot].field_77994_a;
         }

         if (i > this.func_70297_j_() - this.stacks[slot].field_77994_a) {
            i = this.func_70297_j_() - this.stacks[slot].field_77994_a;
         }

         if (i == 0) {
            return toAdd;
         }

         this.stacks[slot].field_77994_a += i;
         this.stacks[slot].field_77992_b = 5;
         return toAdd - i;
      }
   }

   private int storeItemStack(ItemStack stack) {
      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] != null
            && this.stacks[i].func_77973_b() == stack.func_77973_b()
            && this.stacks[i].func_77985_e()
            && this.stacks[i].field_77994_a < this.stacks[i].func_77976_d()
            && this.stacks[i].field_77994_a < this.func_70297_j_()
            && (!this.stacks[i].func_77981_g() || this.stacks[i].func_77960_j() == stack.func_77960_j())
            && ItemStack.func_77970_a(this.stacks[i], stack)) {
            return i;
         }
      }

      return -1;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      NBTTagList slots = nbt.func_150295_c("Slots", 10);

      for (int i = 0; i < Math.min(slots.func_74745_c(), this.func_70302_i_()); i++) {
         NBTTagCompound tag = slots.func_150305_b(i);
         this.stacks[tag.func_74771_c("Slot")] = ItemStack.func_77949_a(tag);
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagList slots = new NBTTagList();

      for (int i = 0; i < this.func_70302_i_(); i++) {
         if (this.stacks[i] != null) {
            NBTTagCompound tag = this.stacks[i].func_77955_b(new NBTTagCompound());
            tag.func_74774_a("Slot", (byte)i);
            slots.func_74742_a(tag);
         }
      }

      nbt.func_74782_a("Slots", slots);
      return nbt;
   }

   public ItemStack func_70301_a(int slot) {
      return this.stacks[slot];
   }

   public ItemStack func_70298_a(int slot, int amount) {
      ItemStack stack = this.func_70301_a(slot);
      if (stack != null) {
         if (stack.field_77994_a > amount) {
            stack = stack.func_77979_a(amount);
            this.func_70296_d();
         } else {
            this.func_70299_a(slot, null);
         }
      }

      return stack;
   }

   public ItemStack func_70304_b(int slot) {
      ItemStack stack = this.func_70301_a(slot);
      this.func_70299_a(slot, null);
      return stack;
   }

   public void func_70299_a(int slot, ItemStack stack) {
      this.stacks[slot] = stack;
      if (stack != null && stack.field_77994_a > this.func_70297_j_()) {
         stack.field_77994_a = this.func_70297_j_();
      }

      this.func_70296_d();
   }

   public boolean func_145818_k_() {
      return false;
   }

   public void func_70296_d() {
      ItemStack stack = this.getContainerItem();
      if (stack != null && !this.thePlayer.field_70170_p.field_72995_K) {
         this.writeToNBT(stack.func_77978_p());
      }
   }

   public boolean func_70300_a(EntityPlayer player) {
      if (this.containerItem == null && this.factory != null) {
         ItemStack stack = this.getContainerItem();
         return stack != null && this.factory.matches(stack);
      } else {
         return true;
      }
   }

   public void func_70295_k_() {
   }

   public void func_70305_f() {
   }

   public final boolean func_94041_b(int slot, ItemStack stack) {
      return this.isItemValid(stack);
   }

   public abstract boolean isItemValid(ItemStack var1);
}
