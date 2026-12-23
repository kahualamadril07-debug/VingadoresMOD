package com.fiskmods.fisktag.common.game;

import java.util.Comparator;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagList;

public interface ScoreTally {
   ScoreTally EMPTY = new ScoreTally() {
      @Override
      public NBTTagList writeToNBT() {
         return null;
      }

      @Override
      public void readFromNBT(NBTTagList list) {
      }

      @Override
      public void put(String name, int value) {
      }

      @Override
      public int get(String name) {
         return 0;
      }
   };

   int get(String var1);

   void put(String var1, int var2);

   void readFromNBT(NBTTagList var1);

   NBTTagList writeToNBT();

   default void add(String name, int amount) {
      this.put(name, amount + this.get(name));
   }

   default int get(Entity entity) {
      return this.get(entity.func_70005_c_());
   }

   default void put(Entity entity, int value) {
      this.put(entity.func_70005_c_(), value);
   }

   default void add(Entity entity, int amount) {
      this.add(entity.func_70005_c_(), amount);
   }

   default Comparator<Entity> comparator() {
      return Comparator.comparing(this::get);
   }
}
