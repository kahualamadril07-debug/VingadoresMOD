package com.fiskmods.heroes.common.container;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class InventoryItemFactory<T extends InventoryItem> {
   private static final List<InventoryItemFactory> REGISTRY = new ArrayList<>();
   private static int nextId = -1;
   private final BiFunction<Player, Integer, T> constructorSlot;
   private final BiFunction<Player, ItemStack, T> constructorStack;
   private final Predicate<ItemStack> predicate;
   private int id;

   public static <T extends InventoryItem<T>> void register(InventoryItemFactory<T> factory) {
      factory.id = ++nextId;
      REGISTRY.add(factory);
   }

   public static <T extends InventoryItem<T>> InventoryItemFactory<T> get(int id) {
      return REGISTRY.get(id);
   }

   public InventoryItemFactory(BiFunction<Player, Integer, T> constrSlot, BiFunction<Player, ItemStack, T> constrStack, Predicate<ItemStack> pred) {
      this.constructorSlot = constrSlot;
      this.constructorStack = constrStack;
      this.predicate = pred;
   }

   public T create(Player player, int slot) {
      T t = this.constructorSlot.apply(player, slot);
      t.factory = this;
      return t;
   }

   public T create(Player player, ItemStack stack) {
      T t = this.constructorStack.apply(player, stack);
      t.factory = this;
      return t;
   }

   public int getId() {
      return this.id;
   }

   public boolean matches(ItemStack stack) {
      return stack != null && this.predicate.test(stack);
   }

   public byte locate(Player player, Predicate<T> pred) {
      InventoryPlayer inventory = player.inventory;
      byte slot = -1;

      for (byte b = 0; b < inventory.mainInventory.length; b++) {
         ItemStack stack = inventory.mainInventory[b];
         if (this.matches(stack)) {
            if (slot < 0) {
               slot = b;
            }

            if (pred == null || pred.test(this.create(player, b))) {
               return b;
            }
         }
      }

      return slot;
   }

   public byte locate(Player player) {
      return this.locate(player, t -> t.getFirstItemStack() != null);
   }

   public byte locateAny(Player player) {
      return this.locate(player, null);
   }

   public void openGui(Player player) {
      ItemStack stack = player.inventory.getCurrentItem();
      if (stack != null && !stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      player.openGui("fiskheroes", 0, player.worldObj, this.id, player.inventory.currentItem, 0);
   }
}
