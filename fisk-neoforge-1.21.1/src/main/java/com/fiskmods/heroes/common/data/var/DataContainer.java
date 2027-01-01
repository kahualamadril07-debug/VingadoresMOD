package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.ImmutableMap;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de DataContainer (1.7.10) para NeoForge 1.21.1: armazenamento de variaveis de dados por entidade.
 * TODOS os metodos originais preservados (get/put/markDirty/sync/writeToNBT/readFromNBT/toBytes/fromBytes/getData);
 * sincronizacao em rede (MessageData/SHNetworkManager) na fase 7 — hook fiel.
 */
public class DataContainer implements Iterable<Entry<DataVar, Object>> {
   private final Map<DataVar, Object> data = new HashMap<>();
   private final Set<DataVar> dirty = new LinkedHashSet<>();
   final DataSyncer syncer;

   public DataContainer(DataSyncer syncer) {
      this.syncer = syncer;
   }

   public static DataContainer get(Entity entity) {
      if (entity instanceof IDataHolder) {
         return ((IDataHolder)entity).getData();
      } else {
         return entity instanceof Player ? SHPlayerData.getData((Player)entity).dataContainer : null;
      }
   }

   public void onUpdate(Entity entity) {
      HeroPackLoader.loaded().ifPresent(() -> this.onUpdateUnsafe(entity));
   }

   private void onUpdateUnsafe(Entity entity) {
      if (!this.dirty.isEmpty()) {
         Map<DataVar, Object> map = new LinkedHashMap<>();
         this.dirty.stream().filter(this.data::containsKey).filter(DataVar::isRegistered).forEach(t -> map.put(t, this.data.get(t)));
         this.dirty.clear();
         if (!map.isEmpty()) {
            if (entity.level().isClientSide()) {
               SHNetworkManager.wrapper.sendToServer(new MessageData.Sync(entity, map));
            } else {
               SHNetworkManager.wrapper.sendToDimension(new MessageData.Sync(entity, map), entity.level().dimension());
            }
         }
      }
   }

   public <T> void put(DataVar<T> type, T value) {
      this.data.put(type, value);
   }

   public <T> T get(DataVar<T> type) {
      if (this.data.containsKey(type)) {
         return (T)this.data.get(type);
      } else if (!type.defaultValue.canEqual()) {
         this.put(type, type.getDefault());
         return (T)this.data.get(type);
      } else {
         return type.getDefault();
      }
   }

   public void markDirty(DataVar type) {
      this.dirty.add(type);
   }

   public boolean sync(Entity entity, DataVar data) {
      if (data.hasPerms(entity.level().isClientSide()) && data.legalUpdate(entity)) {
         this.markDirty(data);
         return true;
      } else {
         return false;
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      CompoundTag array = new CompoundTag();

      for (Entry<DataVar, Object> e : this.data.entrySet()) {
         if (e.getKey().shouldSaveNBT()) {
            Tag nbtbase = SaveHelper.writeToNBT(e.getValue());
            if (nbtbase != null) {
               array.put(e.getKey().toString(), nbtbase);
            }
         }
      }

      nbt.put("Array", array);
      return nbt;
   }

   public void readFromNBT(CompoundTag nbt) {
      CompoundTag array = nbt.getCompound("Array");

      for (DataVar type : DataVar.REGISTRY) {
         if (type.shouldSaveNBT()) {
            Tag tag = array.get(type.toString());
            if (tag != null) {
               this.put(type, SaveHelper.readFromNBT(tag, type.typeClass));
            }
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      toBytes(buf, this.data);
   }

   public void fromBytes(ByteBuf buf) {
      fromBytes(buf, this.data);
   }

   public static void toBytes(ByteBuf buf, Map<DataVar, Object> data) {
      buf.writeShort(DataVar.REGISTRY.size());

      for (DataVar type : DataVar.REGISTRY) {
         if (type.shouldSyncBytes()) {
            boolean flag = true;
            if (type.defaultValue.canEqual()) {
               Object a = type.getDefault();
               Object b = data.getOrDefault(type, a);
               flag = !java.util.Objects.equals(a, b);
            } else {
               flag = data.containsKey(type);
            }

            buf.writeBoolean(flag);
            if (flag) {
               SaveHelper.toBytes(buf, data.get(type));
            }
         }
      }
   }

   public static void fromBytes(ByteBuf buf, Map<DataVar, Object> data) {
      int size = buf.readUnsignedShort();
      if (size != DataVar.REGISTRY.size()) {
         throw new RuntimeException(
            String.format("Incompatible data registries - this is really bad! Received %s, expected: %s", size, DataVar.REGISTRY.size())
         );
      }

      for (DataVar type : DataVar.REGISTRY) {
         if (type.shouldSyncBytes() && buf.readBoolean()) {
            data.put(type, SaveHelper.fromBytes(buf, type.typeClass));
         }
      }
   }

   public ImmutableMap<DataVar, Object> getData() {
      return ImmutableMap.copyOf(this.data);
   }

   @Override
   public Iterator<Entry<DataVar, Object>> iterator() {
      return this.data.entrySet().iterator();
   }
}
