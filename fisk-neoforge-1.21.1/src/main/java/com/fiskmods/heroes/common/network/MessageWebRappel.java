package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageWebRappel (1.7.10): rolagem de rappel (cliente -> servidor). */
public class MessageWebRappel extends AbstractMessage<MessageWebRappel> {
   private int id;
   private int direction;

   public MessageWebRappel() {
   }

   public MessageWebRappel(int id, int direction) {
      this.id = id;
      this.direction = direction;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.direction = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.direction);
   }

   @Override
   public void receive() {
      EntityWebRope entity = this.getEntity(EntityWebRope.class, this.id);
      if (entity != null) {
         entity.rappel(this.direction);
      }
   }
}
