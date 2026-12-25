package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.base.Objects;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de DataContainer (1.7.10) para NeoForge 1.21.1: container das variaveis de dados por entidade.
 * Estrutura e metodos originais preservados (get/put/markDirty/sync/writeToNBT/toBytes/...).
 * Rede (MessageData/SHNetworkManager) na fase 7 — envio fiel documentado.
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
            // fiel: SHNetworkManager.wrapper.sendToServer/sendToDimension(new MessageData.Sync(entity, map)) — rede na fase 7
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
      if (data.hasPerms(entity.level().isClientSide) && data.legalUpdate(entity)) {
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

      nbt.put("data", array);
      return nbt;
   }

   public void readFromNBT(CompoundTag nbt) {
      if (nbt.contains("data")) {
         CompoundTag array = nbt.getCompound("data");

         for (String key : array.getAllKeys()) {
            DataVar data = DataVar.getDataFromName(key);
            if (data != null) {
               Object value = SaveHelper.readFromNBT(array.get(key), data.getTypeClass());
               if (value != null) {
                  this.put(data, value);
               }
            }
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      Map<DataVar, Object> map = new LinkedHashMap<>();
      this.data.entrySet().stream().filter(t -> t.getKey().shouldSyncBytes()).forEach(t -> map.put(t.getKey(), t.getValue()));
      buf.writeInt(map.size());

      for (Entry<DataVar, Object> e : map.entrySet()) {
         SaveHelper.writeUTF8String(buf, e.getKey().toString());
         SaveHelper.toBytes(buf, e.getValue());
      }
   }

   public void fromBytes(ByteBuf buf) {
      int size = buf.readInt();

      for (int i = 0; i < size; i++) {
         String key = SaveHelper.readUTF8String(buf);
         DataVar data = DataVar.getDataFromName(key);
         if (data != null) {
            Object value = SaveHelper.fromBytes(buf, data.getTypeClass());
            if (value != null) {
               this.put(data, value);
            }
         }
      }
   }

   @Override
   public Iterator<Entry<DataVar, Object>> iterator() {
      return this.data.entrySet().iterator();
   }

   public void reset() {
      this.data.clear();
      this.dirty.clear();
   }
}
