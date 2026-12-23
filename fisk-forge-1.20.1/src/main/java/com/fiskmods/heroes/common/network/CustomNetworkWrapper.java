package com.fiskmods.heroes.common.network;

import com.google.common.base.Throwables;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Port fiel do CustomNetworkWrapper (1.7.10) para o SimpleChannel do Forge
 * 1.20.1. Mesma API publica: registerMessage, sendToAll, sendTo,
 * sendToAllAround, sendToDimension, sendToServer.
 */
public class CustomNetworkWrapper {
   private static final String PROTOCOL = "1";

   private final SimpleChannel channel;

   public CustomNetworkWrapper(String channelName) {
      this.channel = NetworkRegistry.newSimpleChannel(
         new ResourceLocation("fiskheroes", channelName),
         () -> PROTOCOL,
         PROTOCOL::equals,
         PROTOCOL::equals
      );

      this.channel.messageBuilder(FiskPayloadClientbound.class, 0, NetworkDirection.PLAY_TO_CLIENT)
         .encoder(FiskPayloadClientbound::encode)
         .decoder(FiskPayloadClientbound::decode)
         .consumerMainThread(FiskPayloadClientbound::handle)
         .add();

      this.channel.messageBuilder(FiskPayloadServerbound.class, 1, NetworkDirection.PLAY_TO_SERVER)
         .encoder(FiskPayloadServerbound::encode)
         .decoder(FiskPayloadServerbound::decode)
         .consumerMainThread(FiskPayloadServerbound::handle)
         .add();
   }

   public SimpleChannel getChannel() {
      return this.channel;
   }

   @SuppressWarnings("unchecked")
   public <REQ extends IMessage, REPLY extends IMessage> void registerMessage(
      Class<? extends IMessageHandler<REQ, REPLY>> messageHandler, Class<REQ> requestMessageType, int discriminator, Side side
   ) {
      // Codec compartilhado entre os lados, igual ao SimpleIndexedCodec do
      // 1.7.10: o mesmo id decodifica em qualquer lado. O lado registrado
      // determina onde o HANDLER existia no original; aqui o sentido do
      // payload (Clientbound/Serverbound) cumpre esse papel.
      Supplier<IMessage> factory = () -> (IMessage)instantiateMessage(requestMessageType);
      FiskPayloadBase.REGISTRY.put(discriminator, factory);
      ID_REGISTRY.put(requestMessageType, discriminator);
   }

   protected static final java.util.Map<Class<? extends IMessage>, Integer> ID_REGISTRY = new java.util.HashMap<>();

   static Object instantiateMessage(Class<? extends IMessage> type) {
      try {
         return type.getDeclaredConstructor().newInstance();
      } catch (Exception e) {
         throw Throwables.propagate(e);
      }
   }

   private static int idOf(IMessage message) {
      Integer id = ID_REGISTRY.get(message.getClass());
      if (id == null) {
         throw new IllegalStateException("Mensagem nao registrada: " + message.getClass().getName());
      }
      return id;
   }

   public void sendToAll(IMessage message) {
      this.channel.send(PacketDistributor.ALL.noArg(), new FiskPayloadClientbound(idOf(message), message));
   }

   public void sendTo(IMessage message, ServerPlayer player) {
      this.channel.send(PacketDistributor.PLAYER.with(() -> player), new FiskPayloadClientbound(idOf(message), message));
   }

   public void sendToAllAround(IMessage message, TargetPoint point) {
      this.channel.send(
         PacketDistributor.NEAR.with(() -> new PacketDistributor.TargetPoint(
            point.x, point.y, point.z, point.range, dimensionKey(point.dimension)
         )),
         new FiskPayloadClientbound(idOf(message), message)
      );
   }

   public void sendToDimension(IMessage message, int dimensionId) {
      this.channel.send(
         PacketDistributor.DIMENSION.with(() -> dimensionKey(dimensionId)),
         new FiskPayloadClientbound(idOf(message), message)
      );
   }

   public void sendToServer(IMessage message) {
      this.channel.sendToServer(new FiskPayloadServerbound(idOf(message), message));
   }

   /**
    * Dimensoes vanilla por id numerico (igual ao 1.7.10). Dimensoes proprias
    * do mod serao registradas nas fases de conteudo.
    */
   public static ResourceKey<Level> dimensionKey(int dimensionId) {
      switch (dimensionId) {
         case -1:
            return Level.NETHER;
         case 1:
            return Level.END;
         case 0:
         default:
            return Level.OVERWORLD;
      }
   }

   /** Port fiel do enum Side (cpw.mods.fml.relauncher.Side). */
   public enum Side {
      CLIENT,
      SERVER;

      public boolean isClient() {
         return this == CLIENT;
      }

      public boolean isServer() {
         return this == SERVER;
      }
   }
}
