package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageSyncEliminations;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.world.World;

public class EliminationMap {
   private final Multimap<String, EliminationMap.Elimination> map = HashMultimap.create();
   private boolean dirty;

   public EliminationMap() {
   }

   public EliminationMap(NBTTagList list) {
      for (int i = 0; i < list.func_74745_c(); i++) {
         NBTTagCompound tag = list.func_150305_b(i);
         if (tag.func_150297_b("Targets", 8)) {
            NBTTagList targets = tag.func_150295_c("Targets", 8);
            String owner = tag.func_74779_i("Owner");

            for (int j = 0; j < targets.func_74745_c(); j++) {
               this.map.put(owner, new EliminationMap.Elimination(targets.func_150307_f(j)));
            }
         }
      }
   }

   public EliminationMap(ByteBuf buf) {
      int l = ByteBufUtils.readVarInt(buf, 2);

      for (int i = 0; i < l; i++) {
         String owner = ByteBufUtils.readUTF8String(buf);
         int targets = ByteBufUtils.readVarInt(buf, 2);

         for (int j = 0; j < targets; j++) {
            this.map.put(owner, new EliminationMap.Elimination(ByteBufUtils.readUTF8String(buf)));
         }
      }
   }

   public void update(World world) {
      if (this.dirty) {
         FTNetworkManager.wrapper.sendToDimension(new MessageSyncEliminations(this), world.field_73011_w.field_76574_g);
         this.dirty = false;
      }
   }

   public void markDirty() {
      this.dirty = true;
   }

   public void reset() {
      this.map.clear();
   }

   public void copyFrom(EliminationMap eliminations) {
      this.map.clear();
      this.map.putAll(eliminations.map);
   }

   public void put(String name, EliminationMap.Elimination value) {
      this.map.put(name, value);
   }

   public Collection<EliminationMap.Elimination> get(String name) {
      return this.map.get(name);
   }

   public boolean isEliminated(String name) {
      return this.map.values().stream().anyMatch(t -> t.name.equals(name));
   }

   public Collection<EliminationMap.Elimination> get(Entity entity) {
      return this.get(entity.func_70005_c_());
   }

   public void put(Entity owner, Entity target) {
      this.put(owner.func_70005_c_(), new EliminationMap.Elimination(target.func_70005_c_()));
   }

   public boolean isEliminated(Entity entity) {
      return this.isEliminated(entity.func_70005_c_());
   }

   public NBTTagList writeToNBT() {
      NBTTagList list = new NBTTagList();

      for (Entry<String, Collection<EliminationMap.Elimination>> e : this.map.asMap().entrySet()) {
         NBTTagCompound tag = new NBTTagCompound();
         NBTTagList targets = new NBTTagList();
         e.getValue().forEach(t -> targets.func_74742_a(new NBTTagString(t.name)));
         tag.func_74778_a("Owner", e.getKey());
         tag.func_74782_a("Targets", targets);
         list.func_74742_a(tag);
      }

      return list;
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeVarInt(buf, this.map.keySet().size(), 2);

      for (Entry<String, Collection<EliminationMap.Elimination>> e : this.map.asMap().entrySet()) {
         ByteBufUtils.writeUTF8String(buf, e.getKey());
         ByteBufUtils.writeVarInt(buf, e.getValue().size(), 2);
         e.getValue().forEach(t -> ByteBufUtils.writeUTF8String(buf, t.name));
      }
   }

   @Override
   public String toString() {
      return this.map.toString();
   }

   public static class Elimination {
      private final String name;
      private EntityPlayer player;

      public Elimination(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }

      public EntityPlayer get(World world) {
         if (this.player == null) {
            this.player = world.func_72924_a(this.name);
         }

         return this.player;
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.name);
      }

      @Override
      public boolean equals(Object obj) {
         if (this == obj) {
            return true;
         }

         if (!(obj instanceof EliminationMap.Elimination)) {
            return false;
         }

         EliminationMap.Elimination other = (EliminationMap.Elimination)obj;
         return Objects.equals(this.name, other.name);
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
