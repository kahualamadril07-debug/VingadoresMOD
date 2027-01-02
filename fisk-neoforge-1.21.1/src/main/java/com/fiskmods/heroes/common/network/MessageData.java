package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de MessageData (1.7.10): sync de DataVars sujas (Sync, cliente<->servidor
 * com eco de permissao) e broadcast completo (Broadcast p/ cliente).
 * NOTA (1.21.1): Side FML vira booleano clientSide (byte 0=cliente, 1=servidor, como o
 * ordinal do Side 1.7); o lado receptor vem de FMLEnvironment.dist (o ctx.side do original);
 * entity por id resolve no level local.
 */
public abstract class MessageData<T extends MessageData<T>> extends AbstractMessage<T> {
   protected int id;
   protected Map<DataVar, Object> data;
   private boolean isReloading;

   private MessageData() {
   }

   private MessageData(Entity entity, Map<DataVar, Object> map) {
      this.id = entity.getId();
      this.data = map;
   }

   @Override
   public final void fromBytes(ByteBuf buf) {
      HeroPackLoader.loaded().ifPresent(() -> {
         this.id = buf.readInt();
         this.fromBytesUnsafe(buf);
      }, () -> this.isReloading = true);
   }

   protected abstract void fromBytesUnsafe(ByteBuf buf);

   @Override
   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
   }

   @Override
   public final void receive() {
      if (!this.isReloading) {
         Entity entity = findEntity(this.id);
         if (entity != null) {
            this.receive(entity);
         }
      }
   }

   protected abstract void receive(Entity entity);


   // NOTA (1.21.1): ramo cliente isolado em @OnlyIn (referencia direta a Minecraft em metodo
   // comum = BootstrapMethodError de verificacao no servidor — molde AbstractMessage.getClientWorld)
   @OnlyIn(Dist.CLIENT)
   private static Entity findEntityClient(int id) {
      var level = net.minecraft.client.Minecraft.getInstance().level;
      return level != null ? level.getEntity(id) : null;
   }

   // equivalente moderno do getEntity(Class, id) do AbstractMessage 1.7
   private static Entity findEntity(int id) {
      if (FMLEnvironment.dist == Dist.CLIENT) {
         Entity entity = findEntityClient(id);
         if (entity != null) {
            return entity;
         }
      }

      MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      if (server != null) {
         for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(id);
            if (entity != null) {
               return entity;
            }
         }
      }

      return null;
   }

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
         DataContainer container = DataContainer.get(entity);
         if (container != null) {
            this.data.forEach((type, value) -> container.put(type, value));
         }
      }
   }

   public static class Sync extends MessageData<MessageData.Sync> {
      private boolean fromClient;

      public Sync() {
      }

      private Sync(Entity entity, Map<DataVar, Object> map, boolean fromClient) {
         super(entity, map);
         this.fromClient = fromClient;
      }

      public Sync(Entity entity, Map<DataVar, Object> map) {
         this(entity, map, entity.level().isClientSide());
      }

      @Override
      protected void fromBytesUnsafe(ByteBuf buf) {
         this.fromClient = (buf.readByte() & 1) == 0;
         this.data = new LinkedHashMap<>();
         int length = buf.readUnsignedShort();

         for (int i = 0; i < length; i++) {
            int varId = buf.readUnsignedShort();
            DataVar type = DataVar.REGISTRY.getObjectById(varId);
            if (type == null) {
               throw new IllegalStateException("Unknown data variable with id " + varId);
            }

            this.data.put(type, SaveHelper.fromBytes(buf, type.getTypeClass()));
         }
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeByte(this.fromClient ? 0 : 1);
         buf.writeShort(this.data.size());

         for (Entry<DataVar, Object> entry : this.data.entrySet()) {
            int varId = DataVar.REGISTRY.getIDForObject(entry.getKey());
            if (varId < 0) {
               throw new IllegalStateException("Unknown data variable missing id: " + entry.getKey());
            }

            buf.writeShort(varId);
            SaveHelper.toBytes(buf, entry.getValue());
         }
      }

      @Override
      protected void receive(Entity entity) {
         boolean receivingClient = FMLEnvironment.dist == Dist.CLIENT;
         if (!receivingClient || !this.fromClient || !FiskHeroes.proxy.isClientPlayer(entity)) {
            Map<DataVar, Object> map = new LinkedHashMap<>();
            boolean senderSideClient = !receivingClient;

            for (Entry<DataVar, Object> entry : this.data.entrySet()) {
               if (!entry.getKey().hasPerms(senderSideClient)) {
                  FiskHeroes.LOGGER.warn(
                     "Player {} tried to set {} to {} on illegal side {}!",
                     entity.getName().getString(),
                     entry.getKey(),
                     entry.getValue(),
                     senderSideClient ? "CLIENT" : "SERVER"
                  );
               } else {
                  entry.getKey().set(entity, entry.getValue());
                  if (!receivingClient && entry.getKey().hasPerms(false)) {
                     map.put(entry.getKey(), entry.getValue());
                  }
               }
            }

            if (!receivingClient && !map.isEmpty()) {
               SHNetworkManager.wrapper.sendToDimension(new MessageData.Sync(entity, map, this.fromClient), entity.level().dimension());
            }
         }
      }
   }
}
