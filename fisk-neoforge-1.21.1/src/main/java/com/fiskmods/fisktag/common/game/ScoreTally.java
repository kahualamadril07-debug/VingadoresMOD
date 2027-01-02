package com.fiskmods.fisktag.common.game;

import java.util.Comparator;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.Entity;

/** Port fiel de ScoreTally (fisktag 1.7.10): placar de pontos por nome de jogador. */
public interface ScoreTally {
   ScoreTally EMPTY = new ScoreTally() {
      @Override
      public ListTag writeToNBT() {
         return null;
      }

      @Override
      public void readFromNBT(ListTag list) {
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

   void readFromNBT(ListTag var1);

   ListTag writeToNBT();

   default void add(String name, int amount) {
      this.put(name, amount + this.get(name));
   }

   default int get(Entity entity) {
      return this.get(entity.getName().getString());
   }

   default void put(Entity entity, int value) {
      this.put(entity.getName().getString(), value);
   }

   default void add(Entity entity, int amount) {
      this.add(entity.getName().getString(), amount);
   }

   default Comparator<Entity> comparator() {
      return Comparator.comparing(this::get);
   }
}
