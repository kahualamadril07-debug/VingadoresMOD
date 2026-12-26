package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SaveHelper;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de InventoryItem (1.7.10): inventario de item (aljava etc.) persistido
 * na tag NBT "Slots" do stack contenedor. Adaptacoes 1.21.1: IInventory vira
 * Container (getItem retorna EMPTY em vez de null; array interno mantem null);
 * tags do stack via SaveHelper (getTag/setTag nao existem na 21.1.1);
 * CrashReport fica na raiz (pacote crash so existe em versoes novas);
 * isEmpty/getMaxStackSize declarados aqui (Container 21.1.1 os declara abstrato/
 * nao tem getMaxStackSize).
 * NOTA: createContainer (ContainerItem/ContainerBasic) adiado para o lote de
 * menus/GUI; o campo animacao de insercao (field_77992_b) nao existe no 1.21.1.
 */
public abstract class InventoryItem<T extends InventoryItem<T>> implements Container {
   public final Player thePlayer;
   public final ItemStack containerItem;
   public final int itemSlot;
   protected ItemStack[] stacks = new ItemStack[this.getContainerSize()];
   InventoryItemFactory<T> factory;

   protected InventoryItem(Player player, ItemStack stack, int slot) {
      this.thePlayer = player;
      this.containerItem = stack;
      this.itemSlot = slot;
      stack = this.getContainerItem();
      if (stack != null && !stack.isEmpty()) {
         this.readFromNBT(SaveHelper.getOrCreateTag(stack));
      }
   }

   public InventoryItem(Player player, ItemStack stack) {
      this(player, stack, -1);
   }

   public InventoryItem(Player player, int slot) {
      this(player, null, slot);
   }

   public AbstractContainerMenu createContainer(Inventory inventory) {
      // NOTA (lote GUI): ContainerItem/ContainerBasic nao portados ainda
      return null;
   }

   @OnlyIn(Dist.CLIENT)
   public abstract AbstractContainerScreen<?> createGui(Inventory inventory);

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
         this.setChanged();
         return true;
      } else {
         return false;
      }
   }

   private boolean addItemStackToInventoryTemp(ItemStack stack) {
      if (stack != null && !stack.isEmpty() && stack.getItem() != null) {
         try {
            if (stack.isDamageableItem()) {
               int slot = this.getFirstEmptyStack();
               if (slot >= 0) {
                  this.stacks[slot] = stack.copy();
                  stack.setCount(0);
                  return true;
               } else {
                  return false;
               }
            } else {
               int stackSize;
               do {
                  stackSize = stack.getCount();
                  stack.setCount(this.storePartialItemStack(stack));
               } while (stack.getCount() > 0 && stack.getCount() < stackSize);

               return stack.getCount() < stackSize;
            }
         } catch (Throwable throwable) {
            CrashReport crash = CrashReport.makeCrashReport(throwable, "Adding item to quiver");
            CrashReportCategory category = crash.addCategory("Item being added");
            category.setDetail("Item ID", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            category.setDetail("Item data", stack.getDamageValue());
            category.setDetail("Item name", stack.getHoverName().getString());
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
      int toAdd = stack.getCount();
      if (stack.getMaxStackSize() == 1) {
         int slot = this.getFirstEmptyStack();
         if (slot < 0) {
            return toAdd;
         }

         if (this.stacks[slot] == null) {
            this.stacks[slot] = stack.copy();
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
            this.stacks[slot] = new ItemStack(item, 0);
            CompoundTag tagCopy = SaveHelper.getTagCopy(stack);
            if (tagCopy != null) {
               this.stacks[slot].applyComponents(SaveHelper.componentsFromTag(tagCopy));
            }
         }

         int i = toAdd;
         if (toAdd > this.stacks[slot].getMaxStackSize() - this.stacks[slot].getCount()) {
            i = this.stacks[slot].getMaxStackSize() - this.stacks[slot].getCount();
         }

         if (i > this.getMaxStackSize() - this.stacks[slot].getCount()) {
            i = this.getMaxStackSize() - this.stacks[slot].getCount();
         }

         if (i == 0) {
            return toAdd;
         }

         this.stacks[slot].setCount(this.stacks[slot].getCount() + i);
         return toAdd - i;
      }
   }

   private int storeItemStack(ItemStack stack) {
      for (int i = 0; i < this.stacks.length; i++) {
         if (this.stacks[i] != null
            && this.stacks[i].getItem() == stack.getItem()
            && this.stacks[i].isStackable()
            && this.stacks[i].getCount() < this.stacks[i].getMaxStackSize()
            && this.stacks[i].getCount() < this.getMaxStackSize()
            && ItemStack.isSameItemSameComponents(this.stacks[i], stack)) {
            return i;
         }
      }

      return -1;
   }

   public void readFromNBT(CompoundTag nbt) {
      ListTag slots = nbt.getList("Slots", Tag.TAG_COMPOUND);

      for (int i = 0; i < Math.min(slots.size(), this.getContainerSize()); i++) {
         CompoundTag tag = slots.getCompound(i);
         this.stacks[tag.getByte("Slot")] = SaveHelper.loadItemStack(tag);
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      ListTag slots = new ListTag();

      for (int i = 0; i < this.getContainerSize(); i++) {
         if (this.stacks[i] != null) {
            CompoundTag tag = SaveHelper.saveItemStack(this.stacks[i]);
            tag.putByte("Slot", (byte) i);
            slots.add(tag);
         }
      }

      nbt.put("Slots", slots);
      return nbt;
   }

   @Override
   public boolean isEmpty() {
      for (ItemStack stack : this.stacks) {
         if (stack != null && !stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   // concreto na base (Container 21.1.1 nao tem getMaxStackSize): teto padrao 99
   public int getMaxStackSize() {
      return 99;
   }

   @Override
   public ItemStack getItem(int slot) {
      ItemStack stack = this.stacks[slot];
      return stack != null ? stack : ItemStack.EMPTY;
   }

   @Override
   public ItemStack removeItem(int slot, int amount) {
      ItemStack stack = this.getItem(slot);
      if (!stack.isEmpty()) {
         if (stack.getCount() > amount) {
            stack = stack.split(amount);
            this.setChanged();
         } else {
            this.setItem(slot, null);
         }
      }

      return stack;
   }

   @Override
   public ItemStack removeItemNoUpdate(int slot) {
      ItemStack stack = this.getItem(slot);
      this.setItem(slot, null);
      return stack;
   }

   @Override
   public void setItem(int slot, ItemStack stack) {
      this.stacks[slot] = stack;
      if (stack != null && !stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public boolean hasCustomName() {
      return false;
   }

   @Override
   public void setChanged() {
      ItemStack stack = this.getContainerItem();
      if (stack != null && !this.thePlayer.level().isClientSide()) {
         this.writeToNBT(SaveHelper.getOrCreateTag(stack));
      }
   }

   @Override
   public boolean stillValid(Player player) {
      if (this.containerItem == null && this.factory != null) {
         ItemStack stack = this.getContainerItem();
         return stack != null && this.factory.matches(stack);
      } else {
         return true;
      }
   }

   @Override
   public void clearContent() {
      for (int i = 0; i < this.stacks.length; i++) {
         this.stacks[i] = null;
      }

      this.setChanged();
   }

   @Override
   public void startOpen(Player player) {
   }

   @Override
   public void stopOpen(Player player) {
   }

   @Override
   public final boolean canPlaceItem(int slot, ItemStack stack) {
      return this.isItemValid(stack);
   }

   public abstract boolean isItemValid(ItemStack stack);
}
