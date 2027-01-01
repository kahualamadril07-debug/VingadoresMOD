package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.event.TickrateHandler;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageForceSlow (1.7.10): slow global do servidor (servidor -> cliente). */
public class MessageForceSlow extends AbstractMessage<MessageForceSlow> {
   private float forceSlow;

   public MessageForceSlow() {
   }

   public MessageForceSlow(float f) {
      this.forceSlow = f;
   }

   public void fromBytes(ByteBuf buf) {
      this.forceSlow = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat(this.forceSlow);
   }

   @Override
   public void receive() {
      TickrateHandler.INSTANCE.forceSlow = this.forceSlow;
   }
}
