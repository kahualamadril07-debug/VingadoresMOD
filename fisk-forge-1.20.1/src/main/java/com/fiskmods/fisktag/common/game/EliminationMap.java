package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageSyncEliminations;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.level.Level;

public class EliminationMap {
   private final Multimap<String, EliminationMap.Elimination> map = HashMultimap.create();
   private boolean dirty;

   public EliminationMap() {
   }

   public EliminationMap(ListTag list) {
      for (int i = 0; i < list.tagCount(); i++) {
         CompoundTag tag = list.getCompoundTagAt(i);
         if (tag.hasKey("Targets", 8)) {
            ListTag targets = tag.getTagList("Targets", 8);
            String owner = tag.getString("Owner");

            for (int j = 0; j < targets.tagCount(); j++) {
               this.map.put(owner, new EliminationMap.Elimination(targets.getStringTagAt(j)));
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

   public void update(Level world) {
      if (this.dirty) {
         FTNetworkManager.wrapper.sendToDimension(new MessageSyncEliminations(this), world.provider.dimensionId);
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
      return this.get(entity.getCommandSenderName());
   }

   public void put(Entity owner, Entity target) {
      this.put(owner.getCommandSenderName(), new EliminationMap.Elimination(target.getCommandSenderName()));
   }

   public boolean isEliminated(Entity entity) {
      return this.isEliminated(entity.getCommandSenderName());
   }

   public ListTag writeToNBT() {
      ListTag list = new ListTag();

      for (Entry<String, Collection<EliminationMap.Elimination>> e : this.map.asMap().entrySet()) {
         CompoundTag tag = new CompoundTag();
         ListTag targets = new ListTag();
         e.getValue().forEach(t -> targets.appendTag(new StringTag(t.name)));
         tag.setString("Owner", e.getKey());
         tag.setTag("Targets", targets);
         list.appendTag(tag);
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
      private Player player;

      public Elimination(String name) {
         this.name = name;
      }

      public String getName() {
         return this.name;
      }

      public Player get(Level world) {
         if (this.player == null) {
            this.player = world.getPlayerEntityByName(this.name);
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
