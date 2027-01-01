package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.world.sfx.SFXType;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** Port fiel de MessageSFX (1.7.10): efeito especial disparado (servidor -> cliente). */
public class MessageSFX extends AbstractMessage<MessageSFX> {
   private SFXType type;
   private byte[] data;

   public MessageSFX() {
   }

   public MessageSFX(SFXType type, byte[] data) {
      this.type = type;
      this.data = data;
   }

   public void fromBytes(ByteBuf buf) {
      this.type = SFXType.values()[(buf.readByte() & 255) % SFXType.values().length];
      this.data = new byte[buf.readableBytes()];
      buf.readBytes(this.data);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.type.ordinal());
      buf.writeBytes(this.data);
   }

   @Override
   public void receive() {
      this.type.handler.accept(this.getWorld(), Unpooled.copiedBuffer(this.data));
   }
}
