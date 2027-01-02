package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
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
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Port de FTNetworkManager (fisktag 1.7.10): canal de rede do submod, espelhando a
 * estrutura do SHNetworkManager do port (payloads genericos fisktag:main_client/main_server
 * com discriminador + bytes do AbstractMessage; sem a classe FiskNetworkWrapper do 1.7).
 *
 * <p>F9g: registrados os discriminadores das mensagens portadas neste lote (numeros originais
 * preservados, ordem do ctor original): 3 OverlayMessage, 5 SyncEliminations, 7 SyncExperience,
 * 8 SetConfiguration, 10 ScoreEvent, 11 RoundStart, 18-20 FTSession.{Enable,SyncGame,StopGame},
 * 21-25 ControlPoint.{StartWatching,StopWatching,SyncBalance,SyncProgress,Capture} e os de escudo
 * (26 ShieldCreate, 27/28 ShieldBarrier.{Destroy,SyncHealth}, da F9d).
 * F9h: registrados os demais discriminadores do ctor original — 0 ReloadChunks, 1 SyncBiomes,
 * 2 SyncHealth, 4 SyncMatchInfo, 6 SyncPlayerState, 9 DeathMessage, 12 LaserImpact,
 * 13 ShuffleAlert, 14 LoadoutOverride, 15 Bounty (CLIENT); 16 SelectClass (SERVER);
 * 17 SelectWeapon (ambos os lados); 29 MessageFTScoreboard.View (SERVER);
 * 30 MessageFTScoreboard.Sync (CLIENT).</p>
 */
public class FTNetworkManager {
   public static final Wrapper wrapper = new Wrapper();

   private static final Map<Integer, Supplier<? extends AbstractMessage<?>>> CLIENT_MESSAGES = new HashMap<>();
   private static final Map<Integer, Supplier<? extends AbstractMessage<?>>> SERVER_MESSAGES = new HashMap<>();
   private static final Map<Class<?>, Integer> DISCRIMINATORS = new HashMap<>();

   static {
      // numeros do ctor original do FTNetworkManager (1.7.10)
      client(0, MessageReloadChunks.class, MessageReloadChunks::new);
      client(1, MessageSyncBiomes.class, MessageSyncBiomes::new);
      client(2, MessageSyncHealth.class, MessageSyncHealth::new);
      client(3, MessageOverlayMessage.class, MessageOverlayMessage::new);
      client(4, MessageSyncMatchInfo.class, MessageSyncMatchInfo::new);
      client(5, MessageSyncEliminations.class, MessageSyncEliminations::new);
      client(6, MessageSyncPlayerState.class, MessageSyncPlayerState::new);
      client(7, MessageSyncExperience.class, MessageSyncExperience::new);
      client(8, MessageSetConfiguration.class, MessageSetConfiguration::new);
      client(9, MessageDeathMessage.class, MessageDeathMessage::new);
      client(10, MessageScoreEvent.class, MessageScoreEvent::new);
      client(11, MessageRoundStart.class, MessageRoundStart::new);
      client(12, MessageLaserImpact.class, MessageLaserImpact::new);
      client(13, MessageShuffleAlert.class, MessageShuffleAlert::new);
      client(14, MessageLoadoutOverride.class, MessageLoadoutOverride::new);
      client(15, MessageBounty.class, MessageBounty::new);
      server(16, MessageSelectClass.class, MessageSelectClass::new);
      client(17, MessageSelectWeapon.class, MessageSelectWeapon::new);
      server(17, MessageSelectWeapon.class, MessageSelectWeapon::new);
      client(18, MessageFTSession.Enable.class, MessageFTSession.Enable::new);
      client(19, MessageFTSession.SyncGame.class, MessageFTSession.SyncGame::new);
      client(20, MessageFTSession.StopGame.class, MessageFTSession.StopGame::new);
      client(21, MessageControlPoint.StartWatching.class, MessageControlPoint.StartWatching::new);
      client(22, MessageControlPoint.StopWatching.class, MessageControlPoint.StopWatching::new);
      client(23, MessageControlPoint.SyncBalance.class, MessageControlPoint.SyncBalance::new);
      client(24, MessageControlPoint.SyncProgress.class, MessageControlPoint.SyncProgress::new);
      client(25, MessageControlPoint.Capture.class, MessageControlPoint.Capture::new);
      client(26, MessageShieldCreate.class, MessageShieldCreate::new);
      client(27, MessageShieldBarrier.Destroy.class, MessageShieldBarrier.Destroy::new);
      client(28, MessageShieldBarrier.SyncHealth.class, MessageShieldBarrier.SyncHealth::new);
      server(29, MessageFTScoreboard.View.class, MessageFTScoreboard.View::new);
      client(30, MessageFTScoreboard.Sync.class, MessageFTScoreboard.Sync::new);
   }

   private static void client(int discriminator, Class<?> type, Supplier<? extends AbstractMessage<?>> supplier) {
      CLIENT_MESSAGES.put(discriminator, supplier);
      DISCRIMINATORS.put(type, discriminator);
   }

   private static void server(int discriminator, Class<?> type, Supplier<? extends AbstractMessage<?>> supplier) {
      SERVER_MESSAGES.put(discriminator, supplier);
      DISCRIMINATORS.put(type, discriminator);
   }

   private FTNetworkManager() {
   }

   // fiel: registerPackets() original — no 1.21.1 via RegisterPayloadHandlersEvent (molde SHNetworkManager)
   public static void registerPayloads(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToClient(FtClientPacket.TYPE, FtClientPacket.STREAM_CODEC, FTNetworkManager::handleClient);
      registrar.playToServer(FtServerPacket.TYPE, FtServerPacket.STREAM_CODEC, FTNetworkManager::handleServer);
   }

   private static void handleClient(FtClientPacket packet, IPayloadContext context) {
      dispatch(CLIENT_MESSAGES, packet, context);
   }

   private static void handleServer(FtServerPacket packet, IPayloadContext context) {
      dispatch(SERVER_MESSAGES, packet, context);
   }

   private static void dispatch(Map<Integer, Supplier<? extends AbstractMessage<?>>> messages, FtPayload packet, IPayloadContext context) {
      AbstractMessage<?> message = instantiate(messages, packet);
      if (message != null) {
         context.enqueueWork(() -> {
            message.sender = context.player();
            message.receive();
         });
      }
   }

   private static AbstractMessage<?> instantiate(Map<Integer, Supplier<? extends AbstractMessage<?>>> messages, FtPayload packet) {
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

   private static StreamCodec<RegistryFriendlyByteBuf, ?> payloadCodec(BiFunction<Integer, byte[], ? extends FtPayload> factory) {
      return StreamCodec.composite(
         ByteBufCodecs.VAR_INT, FtPayload::discriminator,
         ByteBufCodecs.byteArray(2097152), FtPayload::data,
         factory
      );
   }

   // payload generico do canal fisktag (discriminador + bytes da mensagem), um tipo por direcao
   public interface FtPayload extends CustomPacketPayload {
      int discriminator();

      byte[] data();
   }

   public record FtClientPacket(int discriminator, byte[] data) implements FtPayload {
      public static final CustomPacketPayload.Type<FtClientPacket> TYPE =
         new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("fisktag", "main_client"));
      public static final StreamCodec<RegistryFriendlyByteBuf, FtClientPacket> STREAM_CODEC =
         (StreamCodec<RegistryFriendlyByteBuf, FtClientPacket>)payloadCodec(FtClientPacket::new);

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public record FtServerPacket(int discriminator, byte[] data) implements FtPayload {
      public static final CustomPacketPayload.Type<FtServerPacket> TYPE =
         new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("fisktag", "main_server"));
      public static final StreamCodec<RegistryFriendlyByteBuf, FtServerPacket> STREAM_CODEC =
         (StreamCodec<RegistryFriendlyByteBuf, FtServerPacket>)payloadCodec(FtServerPacket::new);

      @Override
      public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
         return TYPE;
      }
   }

   public static class Wrapper {
      public void sendTo(Object message, ServerPlayer player) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToPlayer(player, new FtClientPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      public void sendToAll(Object message) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToAllPlayers(new FtClientPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      public void sendToServer(Object message) {
         if (message instanceof AbstractMessage<?> msg) {
            PacketDistributor.sendToServer(new FtServerPacket(discriminatorOf(msg), toBytes(msg)));
         }
      }

      public void sendToDimension(Object message, ResourceKey<Level> dimension) {
         if (message instanceof AbstractMessage<?> msg) {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            ServerLevel level = server == null ? null : server.getLevel(dimension);
            if (level != null) {
               PacketDistributor.sendToPlayersInDimension(level, new FtClientPacket(discriminatorOf(msg), toBytes(msg)));
            }
         }
      }
   }
}
