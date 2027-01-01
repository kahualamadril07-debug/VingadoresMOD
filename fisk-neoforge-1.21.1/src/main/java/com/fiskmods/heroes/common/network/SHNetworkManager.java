package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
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
 * <p>NOTA (Fase 7 — lote rede 1): no 1.21.1 o canal FML vira payloads genericos
 * ("fiskheroes:main_client" / "fiskheroes:main_server") carregando discriminador +
 * bytes do AbstractMessage (fromBytes/toBytes preservados), espelhando o codec
 * indexado da 1.7.10 — dois tipos porque o registrar 21.1.1 nao aceita o mesmo
 * tipo nas duas direcoes. Os discriminadores seguem a ordem de registro original;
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
      both(0, MessageData.Sync.class, MessageData.Sync::new);
      both(1, MessageInteraction.class, MessageInteraction::new);
      both(2, MessageTileTrigger.class, MessageTileTrigger::new);
      both(3, MessageSwingOffhand.class, MessageSwingOffhand::new);
      both(4, MessageTriggerSpell.class, MessageTriggerSpell::new);
      both(5, MessageKeyFuncPress.class, MessageKeyFuncPress::new);
      both(8, MessageWallCrawl.class, MessageWallCrawl::new);
      client(14, MessageUpdateStepHeight.class, MessageUpdateStepHeight::new);
      client(20, MessageSyncRules.class, MessageSyncRules::new);
      client(21, MessageKnockback.class, MessageKnockback::new);
      client(22, MessageAddArrowToEntity.class, MessageAddArrowToEntity::new);
      client(23, MessageSetTemperature.class, MessageSetTemperature::new);
      client(24, MessageGrappleArrowCut.class, MessageGrappleArrowCut::new);
      client(25, MessageTeleport.class, MessageTeleport::new);
      client(26, MessageApplyMotion.class, MessageApplyMotion::new);
      client(27, MessageHookEntity.class, MessageHookEntity::new);
      client(30, MessageForceSlow.class, MessageForceSlow::new);
      client(31, MessageTentacle.Anchor.class, MessageTentacle.Anchor::new);
      client(32, MessageTentacle.Sync.class, MessageTentacle.Sync::new);
      client(33, MessageFreezeExplosion.class, MessageFreezeExplosion::new);
      client(36, MessagePlayAnimation.class, MessagePlayAnimation::new);
      client(37, MessageFabricator.Load.class, MessageFabricator.Load::new);
      client(38, MessageCompleteObjective.class, MessageCompleteObjective::new);
      client(39, MessageProjectile.Cast.class, MessageProjectile.Cast::new);
      client(40, MessageProjectile.Discard.class, MessageProjectile.Discard::new);
      client(41, MessageProjectile.Execute.class, MessageProjectile.Execute::new);
      client(42, MessageSFX.class, MessageSFX::new);
      client(43, MessageMarketplaceLicense.Query.class, MessageMarketplaceLicense.Query::new);
      client(44, MessageMarketplaceMissing.class, MessageMarketplaceMissing::new);
      server(46, MessageSuitIteration.class, MessageSuitIteration::new);
      server(47, MessageSuitUpgrade.class, MessageSuitUpgrade::new);
      server(52, MessageWebRappel.class, MessageWebRappel::new);
      server(53, MessageFabricator.Request.class, MessageFabricator.Request::new);
      server(54, MessageFabricator.Unlock.class, MessageFabricator.Unlock::new);
      server(55, MessageEquipment.class, MessageEquipment::new);
      server(56, MessageMarketplaceLicense.Respond.class, MessageMarketplaceLicense.Respond::new);
      both(6, MessageSoundDispatch.AtEntity.class, MessageSoundDispatch.AtEntity::new);
      both(7, MessageSoundDispatch.AtPos.class, MessageSoundDispatch.AtPos::new);
      client(9, MessageBroadcastState.class, MessageBroadcastState::new);
      client(10, MessagePlayerJoin.class, MessagePlayerJoin::new);
      client(11, MessageData.Broadcast.class, MessageData.Broadcast::new);
      client(12, MessageUpdateArmor.class, MessageUpdateArmor::new);
      client(13, MessageUpdateEffects.class, MessageUpdateEffects::new);
      client(15, MessageUpdateArrows.class, MessageUpdateArrows::new);
      client(16, MessageUpdateVanity.class, MessageUpdateVanity::new);
      client(17, MessageUpdateWornSuit.class, MessageUpdateWornSuit::new);
      client(18, MessageUpdateUnlockedSuits.class, MessageUpdateUnlockedSuits::new);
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
      registrar.playToClient(ClientPacket.TYPE, ClientPacket.STREAM_CODEC, SHNetworkManager::handleClient);
      registrar.playToServer(ServerPacket.TYPE, ServerPacket.STREAM_CODEC, SHNetworkManager::handleServer);
   }

   private static void handleClient(ClientPacket packet, IPayloadContext context) {
      dispatch(CLIENT_MESSAGES, packet, context);
   }

   private static void handleServer(ServerPacket packet, IPayloadContext context) {
      dispatch(SERVER_MESSAGES, packet, context);
   }

   private static void dispatch(Map<Integer, Supplier<? extends AbstractMessage<?>>> messages, FiskPayload packet, IPayloadContext context) {
      AbstractMessage<?> message = instantiate(messages, packet);
      if (message != null) {
         context.enqueueWork(() -> {
            message.sender = context.player();
            message.receive();
         });
      }
   }

   private static AbstractMessage<?> instantiate(Map<Integer, Supplier<? extends AbstractMessage<?>>> messages, FiskPayload packet) {
      Supplier<? extends AbstractMessage<?>> supplier = messages.get(packet.discriminator());
      if (supplier == null) {
         return null;
      }

      AbstractMessage<?> message = supplier.get();
      message.fromBytes(Unpooled.wrappedBuffer(packet.data()));
      return message;
   }

   private static byte[] toBytes(AbstractMessage<?> message) {
      ByteBuf buf = Unpooled.buffer();
      message.toBytes(buf);
      byte[] data = new byte[buf.readableBytes()];
      buf.readBytes(data);
      buf.release();
      return data;
   }

   private static int discriminatorOf(AbstractMessage<?> message) {
      Integer discriminator = DISCRIMINATORS.get(message.getClass());
      if (discriminator == null) {
         throw new IllegalArgumentException("Mensagem sem registro de rede: " + message.getClass().getName());
      }

      return discriminator;
   }

   private static StreamCodec<RegistryFriendlyByteBuf, ?> payloadCodec(BiFunction<Integer, byte[], ? extends FiskPayload> factory) {
      return StreamCodec.composite(
         ByteBufCodecs.VAR_INT, FiskPayload::discriminator,
         ByteBufCodecs.byteArray(2097152), FiskPayload::data,
         factory
      );
   }

   // payload generico do canal (discriminador + bytes da mensagem), um tipo por direcao
   public interface FiskPayload extends CustomPacketPayload {
      int discriminator();

      byte[] data();
   }

   public record ClientPacket(int discriminator, byte[] data) implements FiskPayload {
      public static final CustomPacketPayload.Type<ClientPacket> TYPE =
         new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("fiskheroes", "main_client"));
      public static final StreamCodec<RegistryFriendlyByteBuf, ClientPacket> STREAM_CODEC =
         (StreamCodec<RegistryFriendlyByteBuf, ClientPacket>)payloadCodec(ClientPacket::new);

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record ServerPacket(int discriminator, byte[] data) implements FiskPayload {
      public static final CustomPacketPayload.Type<ServerPacket> TYPE =
         new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("fiskheroes", "main_server"));
      public static final StreamCodec<RegistryFriendlyByteBuf, ServerPacket> STREAM_CODEC =
         (StreamCodec<RegistryFriendlyByteBuf, ServerPacket>)payloadCodec(ServerPacket::new);

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public static class Wrapper {
      public void sendToServer(Object message) {
         if (FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT && message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToServer(new ServerPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      public void sendTo(Object message, ServerPlayer player) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToPlayer(player, new ClientPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      public void sendToDimension(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
         if (message instanceof AbstractMessage<?> msg) {
            ServerLevel level = level(dimension);
            if (level != null) {
               PacketDistributor.sendToPlayersInDimension(level, new ClientPacket(discriminatorOf(msg), toBytes(msg)));
            }
         }
      }

      // fiel: sendToAllAround com TargetPoint do FML (dimensao + posicao + raio)
      public void sendToAllAround(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, double x, double y, double z, double range) {
         if (message instanceof AbstractMessage<?> msg) {
            ServerLevel level = level(dimension);
            if (level != null) {
               PacketDistributor.sendToPlayersNear(level, null, x, y, z, range, new ClientPacket(discriminatorOf(msg), toBytes(msg)));
            }
         }
      }

      public void sendToAll(Object message) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToAllPlayers(new ClientPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      private static ServerLevel level(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
         MinecraftServer server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
         return server == null ? null : server.getLevel(dimension);
      }
   }
}
