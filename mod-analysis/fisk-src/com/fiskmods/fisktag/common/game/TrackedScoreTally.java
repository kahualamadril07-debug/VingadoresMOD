package com.fiskmods.fisktag.common.game;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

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
   public void readFromNBT(NBTTagList list) {
      for (int i = 0; i < list.func_74745_c(); i++) {
         NBTTagCompound tag = list.func_150305_b(i);
         this.score.put(tag.func_74779_i("Name"), tag.func_74762_e("Amount"));
      }
   }

   @Override
   public NBTTagList writeToNBT() {
      NBTTagList list = new NBTTagList();

      for (Entry<String, Integer> e : this.score.entrySet()) {
         NBTTagCompound tag = new NBTTagCompound();
         tag.func_74778_a("Name", e.getKey());
         tag.func_74768_a("Amount", e.getValue());
         list.func_74742_a(tag);
      }

      return list;
   }
}
