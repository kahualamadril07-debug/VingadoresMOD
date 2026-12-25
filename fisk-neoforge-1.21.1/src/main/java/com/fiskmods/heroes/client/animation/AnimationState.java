package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

/** Port fiel de AnimationState (1.7.10) — estado de animacao do jogador (fila encadeada). */
public class AnimationState implements Iterable<AnimationEntry>, SaveHelper.ISerializableObject<AnimationState> {
   private final LinkedList<AnimationEntry> entries = new LinkedList<>();
   private final LinkedList<AnimationEntry> queue = new LinkedList<>();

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
   public Tag writeToNBT() {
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

   // fiel: Adapter original — le entrada encadeada de NBT
   public static class Adapter implements SaveHelper.ISaveAdapter<AnimationState> {
      public Adapter() {
      }

      @Override
      public Tag writeToNBT(AnimationState state) {
         return state != null ? state.writeToNBT() : null;
      }

      @Override
      public AnimationState readFromNBT(Tag tag) {
         AnimationState state = new AnimationState();
         if (tag instanceof CompoundTag nbt) {
            AnimationEntry e = AnimationEntry.readFromNBT(nbt);
            if (e != null) {
               state.entries.add(e);
               e.isTop = true;
               e.state = state;
            }
         }

         return state;
      }

      @Override
      public AnimationState fromBytes(ByteBuf buf) {
         AnimationState state = new AnimationState();
         int size = buf.readByte() & 0xFF;

         for (int i = 0; i < size; i++) {
            AnimationEntry e = AnimationEntry.fromBytes(buf);
            if (e != null) {
               state.entries.add(e);
               e.isTop = true;
               e.state = state;
            }
         }

         return state;
      }
   }
}
