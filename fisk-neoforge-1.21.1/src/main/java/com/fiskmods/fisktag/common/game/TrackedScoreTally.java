package com.fiskmods.fisktag.common.game;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/** Port fiel de TrackedScoreTally (fisktag 1.7.10): ScoreTally persistido em lista NBT. */
public class TrackedScoreTally implements ScoreTally {
   private final Map<String, Integer> score = new HashMap<>();

   public TrackedScoreTally() {
   }

   @Override
   public int get(String name) {
      return this.score.getOrDefault(name, 0);
   }

   @Override
   public void put(String name, int value) {
      this.score.put(name, value);
   }

   @Override
   public void readFromNBT(ListTag list) {
      for (int i = 0; i < list.size(); i++) {
         CompoundTag tag = list.getCompound(i);
         this.score.put(tag.getString("Name"), tag.getInt("Amount"));
      }
   }

   @Override
   public ListTag writeToNBT() {
      ListTag list = new ListTag();

      for (Entry<String, Integer> e : this.score.entrySet()) {
         CompoundTag tag = new CompoundTag();
         tag.putString("Name", e.getKey());
         tag.putInt("Amount", e.getValue());
         list.add(tag);
      }

      return list;
   }
}
