package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

public class AnimationState implements Iterable<AnimationEntry>, SaveHelper.ISerializableObject<AnimationState> {
   private LinkedList<AnimationEntry> entries = new LinkedList<>();
   private LinkedList<AnimationEntry> queue = new LinkedList<>();

   public AnimationState() {
   }

   public void update(Entity entity) {
      this.entries.removeIf(t -> t.update(entity));
      this.entries.addAll(this.queue);
      this.queue.clear();
   }

   public boolean removeIf(Predicate<AnimationEntry> p) {
      return this.entries.removeIf(p);
   }

   public boolean contains(Animation anim) {
      return this.entries.stream().anyMatch(t -> t.anim == anim);
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public AnimationEntry getLast() {
      return this.entries.isEmpty() ? null : this.entries.getLast();
   }

   public void add(Animation anim, int maxTicks, AnimationEntry next) {
      this.add(new AnimationEntry(anim, maxTicks, next));
   }

   public void add(Animation anim, int maxTicks) {
      this.add(new AnimationEntry(anim, maxTicks));
   }

   public void add(AnimationEntry e) {
      if (!this.contains(e.anim)) {
         this.entries.forEach(t -> t.isTop = false);
         this.entries.add(e);
         e.isTop = true;
         e.state = this;
      }
   }

   public void queue(AnimationEntry e) {
      if (!this.contains(e.anim)) {
         this.entries.forEach(t -> t.isTop = false);
         this.queue.forEach(t -> t.isTop = false);
         this.queue.add(e);
         e.isTop = true;
         e.state = this;
      }
   }

   public AnimationEntry get(Animation anim) {
      return this.entries.stream().filter(t -> t.anim == anim).findFirst().orElse(null);
   }

   @Override
   public Iterator<AnimationEntry> iterator() {
      return this.entries.iterator();
   }

   @Override
   public NBTBase writeToNBT() {
      return AnimationEntry.writeToNBT(this.getLast());
   }

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.entries.size() & 0xFF);

      for (int i = 0; i < this.entries.size(); i++) {
         AnimationEntry.toBytes(this.entries.get(i), buf);
      }
   }

   public static DataVar.IDataFactory<AnimationState> factory() {
      return DataVar.IDataFactory.create(AnimationState::new, false);
   }

   public static class Adapter implements SaveHelper.ISaveAdapter<AnimationState> {
      public Adapter() {
      }

      public AnimationState readFromNBT(NBTBase tag) {
         AnimationState state = new AnimationState();
         if (tag instanceof NBTTagCompound) {
            AnimationEntry e = AnimationEntry.readFromNBT((NBTTagCompound)tag);
            if (e != null) {
               state.entries.add(e);
               e.isTop = true;
               e.state = state;
            }
         }

         return state;
      }

      public AnimationState fromBytes(ByteBuf buf) {
         AnimationState state = new AnimationState();
         int i = buf.readByte() & 255;

         for (int j = 0; j < i; j++) {
            AnimationEntry e = AnimationEntry.fromBytes(buf);
            if (e != null) {
               state.entries.add(e);
               e.state = state;
               if (j == i - 1) {
                  e.isTop = true;
               }
            }
         }

         return state;
      }
   }
}
