package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.pack.ByteBufSlicer;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackSerializer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.Iterator;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;

/** Port fiel de MessageHeroPacks (1.7.10): pacotes de heropack via rede (sync fatiado + handshake). */
public class MessageHeroPacks {
   public MessageHeroPacks() {
   }

   // fiel: sync(serializer, scope, flushSoundCache, sender) original — fatia o buffer e envia cada pedaco
   // NOTA (1.21.1): fatia de 1_000_000 bytes (original: 2097048) pelos limites de CustomPacketPayload;
   // o receptor reagrupa com ByteBufSlicer independentemente do tamanho das fatias.
   public static void sync(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache, Consumer<Object> sender) {
      ByteBuf buf = Unpooled.buffer();
      buf.writeByte((scope != null ? scope.ordinal() + 1 : 0) & 3 | (flushSoundCache ? 4 : 0));
      buf.writeBoolean(serializer != null);
      if (serializer != null) {
         try {
            serializer.toBytes(buf);
         } catch (IOException e) {
            e.printStackTrace();
         }
      }

      Iterator<ByteBuf> iter = ByteBufSlicer.slice(buf, 1000000).iterator();

      while (iter.hasNext()) {
         sender.accept(new MessageHeroPacks.Sync(iter.next(), !iter.hasNext()));
      }
   }

   public static class FinishSync extends AbstractMessage<MessageHeroPacks.FinishSync> {
      public FinishSync() {
      }

      public void fromBytes(ByteBuf buf) {
      }

      public void toBytes(ByteBuf buf) {
      }

      // fiel: receive original — NOTA (1.21.1): ctx.getServerHandler().playerEntity vira o sender
      // preenchido pela ponte de rede (SHNetworkManager)
      @Override
      public void receive() {
         if (this.sender instanceof ServerPlayer serverPlayer) {
            HeroPackEngine.INSTANCE.finishSyncing(serverPlayer);
         }
      }
   }

   public static class Sync extends AbstractMessage<MessageHeroPacks.Sync> {
      private ByteBuf slice;
      private boolean hasNext;

      public Sync() {
      }

      private Sync(ByteBuf buf, boolean flag) {
         this.slice = buf;
         this.hasNext = flag;
      }

      public void fromBytes(ByteBuf buf) {
         this.hasNext = buf.readBoolean();
         this.slice = buf.slice();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeBoolean(this.hasNext);
         buf.writeBytes(this.slice, this.slice.readableBytes());
      }

      @Override
      public void receive() {
         HeroPackEngine.INSTANCE.receive(this.slice, this.hasNext);
      }
   }
}
