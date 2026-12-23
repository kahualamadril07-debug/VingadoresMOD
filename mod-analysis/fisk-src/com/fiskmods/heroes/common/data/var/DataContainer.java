package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableMap;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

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
         return entity instanceof EntityPlayer ? SHPlayerData.getData((EntityPlayer)entity).dataContainer : null;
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
            if (entity.field_70170_p.field_72995_K) {
               SHNetworkManager.wrapper.sendToServer(new MessageData.Sync(entity, map));
            } else {
               SHNetworkManager.wrapper.sendToDimension(new MessageData.Sync(entity, map), entity.field_71093_bK);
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
      if (data.hasPerms(entity.field_70170_p.field_72995_K ? Side.CLIENT : Side.SERVER) && data.legalUpdate(entity)) {
         this.markDirty(data);
         return true;
      } else {
         return false;
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagCompound array = new NBTTagCompound();

      for (Entry<DataVar, Object> e : this.data.entrySet()) {
         if (e.getKey().shouldSaveNBT()) {
            NBTBase nbtbase = SaveHelper.writeToNBT(e.getValue());
            if (nbtbase != null) {
               array.func_74782_a(e.getKey().toString(), nbtbase);
            }
         }
      }

      nbt.func_74782_a("Array", array);
      return nbt;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      NBTTagCompound array = nbt.func_74775_l("Array");

      for (DataVar type : DataVar.REGISTRY) {
         if (type.shouldSaveNBT()) {
            NBTBase tag = array.func_74781_a(type.toString());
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
      buf.writeShort(DataVar.REGISTRY.func_148742_b().size());

      for (DataVar type : DataVar.REGISTRY) {
         if (type.shouldSyncBytes()) {
            boolean flag = true;
            if (type.defaultValue.canEqual()) {
               Object a = type.getDefault();
               Object b = data.getOrDefault(type, a);
               flag = !Objects.equal(a, b);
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
      if (size != DataVar.REGISTRY.func_148742_b().size()) {
         throw new RuntimeException(
            String.format("Incompatible data registries - this is really bad! Received %s, expected: %s", size, DataVar.REGISTRY.func_148742_b().size())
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
