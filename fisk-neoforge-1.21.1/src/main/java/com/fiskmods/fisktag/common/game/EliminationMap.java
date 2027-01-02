package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageSyncEliminations;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Map.Entry;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de EliminationMap (fisktag 1.7.10): quem eliminou quem (por nome), sincronizado por dimensão.
 *  NOTA (1.21.1): ByteBufUtils do Forge vira SaveHelper (varints fiéis); getPlayerByName vira a busca em players(). */
public class EliminationMap {
   private final Multimap<String, EliminationMap.Elimination> map = HashMultimap.create();
   private boolean dirty;

   public EliminationMap() {
   }

   public EliminationMap(ListTag list) {
      for (int i = 0; i < list.size(); i++) {
         CompoundTag tag = list.getCompound(i);
         if (tag.contains("Targets", Tag.TAG_STRING)) {
            ListTag targets = tag.getList("Targets", Tag.TAG_STRING);
            String owner = tag.getString("Owner");

            for (int j = 0; j < targets.size(); j++) {
               this.map.put(owner, new EliminationMap.Elimination(targets.getString(j)));
            }
         }
      }
   }

   public EliminationMap(ByteBuf buf) {
      int l = SaveHelper.readVarInt(buf, 2);

      for (int i = 0; i < l; i++) {
         String owner = SaveHelper.readUTF8String(buf);
         int targets = SaveHelper.readVarInt(buf, 2);

         for (int j = 0; j < targets; j++) {
            this.map.put(owner, new EliminationMap.Elimination(SaveHelper.readUTF8String(buf)));
         }
      }
   }

   public void update(Level world) {
      if (this.dirty) {
         FTNetworkManager.wrapper.sendToDimension(new MessageSyncEliminations(this), world.dimension());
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
      return this.get(entity.getName().getString());
   }

   public void put(Entity owner, Entity target) {
      this.put(owner.getName().getString(), new EliminationMap.Elimination(target.getName().getString()));
   }

   public boolean isEliminated(Entity entity) {
      return this.isEliminated(entity.getName().getString());
   }

   public ListTag writeToNBT() {
      ListTag list = new ListTag();

      for (Entry<String, Collection<EliminationMap.Elimination>> e : this.map.asMap().entrySet()) {
         CompoundTag tag = new CompoundTag();
         ListTag targets = new ListTag();
         e.getValue().forEach(t -> targets.add(StringTag.valueOf(t.name)));
         tag.putString("Owner", e.getKey());
         tag.put("Targets", targets);
         list.add(tag);
      }

      return list;
   }

   public void toBytes(ByteBuf buf) {
      SaveHelper.writeVarInt(buf, this.map.keySet().size(), 2);

      for (Entry<String, Collection<EliminationMap.Elimination>> e : this.map.asMap().entrySet()) {
         SaveHelper.writeUTF8String(buf, e.getKey());
         SaveHelper.writeVarInt(buf, e.getValue().size(), 2);
         e.getValue().forEach(t -> SaveHelper.writeUTF8String(buf, t.name));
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
            // fiel: world.func_72924_a (getPlayerByName) — 1.21.1 via players()
            this.player = world.players().stream().filter(t -> t.getName().getString().equals(this.name)).findFirst().orElse(null);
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

         if (!(obj instanceof EliminationMap.Elimination other)) {
            return false;
         }

         return Objects.equals(this.name, other.name);
      }

      @Override
      public String toString() {
         return this.name;
      }
   }
}
