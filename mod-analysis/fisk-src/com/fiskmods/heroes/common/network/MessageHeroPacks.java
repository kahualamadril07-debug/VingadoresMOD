package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.pack.ByteBufSlicer;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackSerializer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.Iterator;
import java.util.function.Consumer;

public class MessageHeroPacks {
   public MessageHeroPacks() {
   }

   public static void sync(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache, Consumer<IMessage> sendFunc) {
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

      Iterator<ByteBuf> iter = ByteBufSlicer.slice(buf, 2097048).iterator();

      while (iter.hasNext()) {
         sendFunc.accept(new MessageHeroPacks.Sync(iter.next(), !iter.hasNext()));
      }
   }

   public static class FinishSync extends AbstractMessage<MessageHeroPacks.FinishSync> {
      public FinishSync() {
      }

      public void fromBytes(ByteBuf buf) {
      }

      public void toBytes(ByteBuf buf) {
      }

      @Override
      public void receive() {
         HeroPackEngine.INSTANCE.finishSyncing(this.context.getServerHandler().field_147369_b);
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
