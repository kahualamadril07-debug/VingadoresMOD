package com.fiskmods.heroes.common.container;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class InventoryItemFactory<T extends InventoryItem> {
   private static final List<InventoryItemFactory> REGISTRY = new ArrayList<>();
   private static int nextId = -1;
   private final BiFunction<EntityPlayer, Integer, T> constructorSlot;
   private final BiFunction<EntityPlayer, ItemStack, T> constructorStack;
   private final Predicate<ItemStack> predicate;
   private int id;

   public static <T extends InventoryItem<T>> void register(InventoryItemFactory<T> factory) {
      factory.id = ++nextId;
      REGISTRY.add(factory);
   }

   public static <T extends InventoryItem<T>> InventoryItemFactory<T> get(int id) {
      return REGISTRY.get(id);
   }

   public InventoryItemFactory(BiFunction<EntityPlayer, Integer, T> constrSlot, BiFunction<EntityPlayer, ItemStack, T> constrStack, Predicate<ItemStack> pred) {
      this.constructorSlot = constrSlot;
      this.constructorStack = constrStack;
      this.predicate = pred;
   }

   public T create(EntityPlayer player, int slot) {
      T t = this.constructorSlot.apply(player, slot);
      t.factory = this;
      return t;
   }

   public T create(EntityPlayer player, ItemStack stack) {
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

   public byte locate(EntityPlayer player, Predicate<T> pred) {
      InventoryPlayer inventory = player.field_71071_by;
      byte slot = -1;

      for (byte b = 0; b < inventory.field_70462_a.length; b++) {
         ItemStack stack = inventory.field_70462_a[b];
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

   public byte locate(EntityPlayer player) {
      return this.locate(player, t -> t.getFirstItemStack() != null);
   }

   public byte locateAny(EntityPlayer player) {
      return this.locate(player, null);
   }

   public void openGui(EntityPlayer player) {
      ItemStack stack = player.field_71071_by.func_70448_g();
      if (stack != null && !stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      player.openGui("fiskheroes", 0, player.field_70170_p, this.id, player.field_71071_by.field_70461_c, 0);
   }
}
