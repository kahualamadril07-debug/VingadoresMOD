package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.common.network.Side;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.Entity;

public abstract class MessageData<T extends MessageData<T>> extends AbstractMessage<T> {
   protected int id;
   protected Map<DataVar, Object> data;
   private boolean isReloading;

   private MessageData() {
   }

   private MessageData(Entity entity, Map<DataVar, Object> map) {
      this.id = entity.getEntityId();
      this.data = map;
   }

   public final void fromBytes(ByteBuf buf) {
      HeroPackLoader.loaded().ifPresent(() -> {
         this.id = buf.readInt();
         this.fromBytesUnsafe(buf);
      }, () -> this.isReloading = true);
   }

   protected abstract void fromBytesUnsafe(ByteBuf var1);

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
   }

   @Override
   public final void receive() {
      if (!this.isReloading) {
         Entity entity = this.getEntity(Entity.class, this.id);
         if (entity != null) {
            this.receive(entity);
         }
      }
   }

   protected abstract void receive(Entity var1);

   public static class Broadcast extends MessageData<MessageData.Broadcast> {
      public Broadcast() {
      }

      public Broadcast(Entity entity) {
         super(entity, DataContainer.get(entity).getData());
      }

      @Override
      protected void fromBytesUnsafe(ByteBuf buf) {
         DataContainer.fromBytes(buf, this.data = new HashMap<>());
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         DataContainer.toBytes(buf, this.data);
      }

      @Override
      protected void receive(Entity entity) {
         DataContainer c = DataContainer.get(entity);
         if (c != null) {
            this.data.forEach(c::put);
         }
      }
   }

   public static class Sync extends MessageData<MessageData.Sync> {
      private Side fromSide;

      public Sync() {
      }

      private Sync(Entity entity, Map<DataVar, Object> map, Side from) {
         super(entity, map);
         this.fromSide = from;
      }

      public Sync(Entity entity, Map<DataVar, Object> map) {
         this(entity, map, entity.worldObj.isRemote ? Side.CLIENT : Side.SERVER);
      }

      @Override
      protected void fromBytesUnsafe(ByteBuf buf) {
         this.fromSide = Side.values()[buf.readByte() & 1];
         this.data = new LinkedHashMap<>();
         int l = buf.readUnsignedShort();

         for (int i = 0; i < l; i++) {
            int id = buf.readUnsignedShort();
            DataVar type = DataVar.REGISTRY.getObjectById(id);
            if (type == null) {
               throw new IllegalStateException("Unknown data variable with id " + id);
            }

            this.data.put(type, SaveHelper.fromBytes(buf, type.getTypeClass()));
         }
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeByte(this.fromSide.ordinal());
         buf.writeShort(this.data.size());

         for (Entry<DataVar, Object> e : this.data.entrySet()) {
            int id = DataVar.REGISTRY.getIDForObject(e.getKey());
            if (id < 0) {
               throw new IllegalStateException("Unknown data variable missing id: " + e.getKey().getRegistryName());
            }

            buf.writeShort(id);
            SaveHelper.toBytes(buf, e.getValue());
         }
      }

      @Override
      public void receive(Entity entity) {
         if (!this.context.side.isClient() || !this.fromSide.isClient() || !FiskHeroes.proxy.isClientPlayer(entity)) {
            Map<DataVar, Object> map = new LinkedHashMap<>();
            Side senderSide = this.context.side.isClient() ? Side.SERVER : Side.CLIENT;

            for (Entry<DataVar, Object> e : this.data.entrySet()) {
               if (!e.getKey().hasPerms(senderSide)) {
                  FiskHeroes.LOGGER
                     .warn("Player {} tried to set {} to {} on illegal side {}!", new Object[]{entity.getCommandSenderName(), e.getKey(), e.getValue(), senderSide});
               } else {
                  e.getKey().set(entity, e.getValue());
                  if (this.context.side.isServer() && e.getKey().hasPerms(Side.SERVER)) {
                     map.put(e.getKey(), e.getValue());
                  }
               }
            }

            if (this.context.side.isServer() && !map.isEmpty()) {
               SHNetworkManager.wrapper.sendToDimension(new MessageData.Sync(entity, map, this.fromSide), entity.dimension);
            }
         }
      }
   }
}
