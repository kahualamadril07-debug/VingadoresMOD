package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Port de SHNetworkManager (1.7.10): canal de rede do mod.
 *
 * <p>NOTA (Fase 7 — lote rede 1): no 1.21.1 o canal FML vira um unico
 * CustomPacketPayload generico ("fiskheroes:main") carregando discriminador +
 * bytes do AbstractMessage (fromBytes/toBytes preservados), espelhando o codec
 * indexado da 1.7.10. Os discriminadores seguem a ordem de registro original;
 * mensagens ainda nao portadas ganham seus numeros quando entrarem. O handler
 * preenche AbstractMessage.sender a partir do contexto (como o ctx 1.7).</p>
 */
public class SHNetworkManager {
   public static final Wrapper wrapper = new Wrapper();

   private static final Map<Integer, Supplier<? extends AbstractMessage<?>>> CLIENT_MESSAGES = new HashMap<>();
   private static final Map<Integer, Supplier<? extends AbstractMessage<?>>> SERVER_MESSAGES = new HashMap<>();
   private static final Map<Class<?>, Integer> DISCRIMINATORS = new HashMap<>();

   static {
      // ordem de registro do SHNetworkManager original (Side.CLIENT = playToClient, SERVER = playToServer)
      both(6, MessageSoundDispatch.AtEntity.class, MessageSoundDispatch.AtEntity::new);
      both(7, MessageSoundDispatch.AtPos.class, MessageSoundDispatch.AtPos::new);
      client(19, MessageHeroPacks.Sync.class, MessageHeroPacks.Sync::new);
      client(28, MessageGameboii.Open.class, MessageGameboii.Open::new);
      client(29, MessageGameboii.Load.class, MessageGameboii.Load::new);
      client(34, MessageSHSound.class, MessageSHSound::new);
      client(35, MessageOnGround.class, MessageOnGround::new);
      server(45, MessageItemTrigger.class, MessageItemTrigger::new);
      server(48, MessageGameboii.Save.class, MessageGameboii.Save::new);
      server(49, MessageGameboii.RequestStats.class, MessageGameboii.RequestStats::new);
      server(50, MessageBatfish.class, MessageBatfish::new);
      server(51, MessageHeroPacks.FinishSync.class, MessageHeroPacks.FinishSync::new);
   }

   private static void client(int discriminator, Class<?> type, Supplier<? extends AbstractMessage<?>> supplier) {
      CLIENT_MESSAGES.put(discriminator, supplier);
      DISCRIMINATORS.put(type, discriminator);
   }

   private static void server(int discriminator, Class<?> type, Supplier<? extends AbstractMessage<?>> supplier) {
      SERVER_MESSAGES.put(discriminator, supplier);
      DISCRIMINATORS.put(type, discriminator);
   }

   private static void both(int discriminator, Class<?> type, Supplier<? extends AbstractMessage<?>> supplier) {
      client(discriminator, type, supplier);
      server(discriminator, type, supplier);
   }

   // fiel: registerPackets() original — no 1.21.1 via RegisterPayloadHandlersEvent
   public static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(FiskPacket.TYPE, FiskPacket.STREAM_CODEC, SHNetworkManager::handleClient);
      registrar.playToServer(FiskPacket.TYPE, FiskPacket.STREAM_CODEC, SHNetworkManager::handleServer);
   }

   private static void handleClient(FiskPacket packet, IPayloadContext context) {
      AbstractMessage<?> message = instantiate(CLIENT_MESSAGES, packet);
      if (message != null) {
         context.enqueueWork(() -> {
            message.sender = context.player();
            message.receive();
         });
      }
   }

   private static void handleServer(FiskPacket packet, IPayloadContext context) {
      AbstractMessage<?> message = instantiate(SERVER_MESSAGES, packet);
      if (message != null) {
         context.enqueueWork(() -> {
            message.sender = context.player();
            message.receive();
         });
      }
   }

   private static AbstractMessage<?> instantiate(Map<Integer, Supplier<? extends AbstractMessage<?>>> messages, FiskPacket packet) {
      Supplier<? extends AbstractMessage<?>> supplier = messages.get(packet.discriminator());
      if (supplier == null) {
         return null;
      }

      AbstractMessage<?> message = supplier.get();
      message.fromBytes(Unpooled.wrappedBuffer(packet.data()));
      return message;
   }

   private static FiskPacket toPacket(AbstractMessage<?> message) {
      Integer discriminator = DISCRIMINATORS.get(message.getClass());
      if (discriminator == null) {
         throw new IllegalArgumentException("Mensagem sem registro de rede: " + message.getClass().getName());
      }

      ByteBuf buf = Unpooled.buffer();
      message.toBytes(buf);
      byte[] data = new byte[buf.readableBytes()];
      buf.readBytes(data);
      buf.release();
      return new FiskPacket(discriminator, data);
   }

   // payload generico do canal (discriminador + bytes da mensagem)
   public record FiskPacket(int discriminator, byte[] data) implements CustomPacketPayload {
      public static final CustomPacketPayload.Type<FiskPacket> TYPE =
         new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("fiskheroes", "main"));
      public static final StreamCodec<RegistryFriendlyByteBuf, FiskPacket> STREAM_CODEC = StreamCodec.composite(
         ByteBufCodecs.VAR_INT, FiskPacket::discriminator,
         ByteBufCodecs.byteArray(2097152), FiskPacket::data,
         FiskPacket::new
      );

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public static class Wrapper {
      public void sendToServer(Object message) {
         if (FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT && message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToServer(toPacket(msg));
         }
      }

      public void sendTo(Object message, ServerPlayer player) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToPlayer(player, toPacket(msg));
         }
      }

      public void sendToDimension(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
         if (message instanceof AbstractMessage<?> msg) {
            ServerLevel level = level(dimension);
            if (level != null) {
               PacketDistributor.sendToPlayersInDimension(level, toPacket(msg));
            }
         }
      }

      // fiel: sendToAllAround com TargetPoint do FML (dimensao + posicao + raio)
      public void sendToAllAround(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, double x, double y, double z, double range) {
         if (message instanceof AbstractMessage<?> msg) {
            ServerLevel level = level(dimension);
            if (level != null) {
               PacketDistributor.sendToPlayersNear(level, null, x, y, z, range, toPacket(msg));
            }
         }
      }

      public void sendToAll(Object message) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToAllPlayers(toPacket(msg));
         }
      }

      private static ServerLevel level(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
         MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
         return server == null ? null : server.getLevel(dimension);
      }
   }
}
