package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;

public class MessageOnGround extends AbstractMessage<MessageOnGround> {
   private int id;
   private boolean onGround;

   public MessageOnGround() {
   }

   public MessageOnGround(Entity entity) {
      this.id = entity.func_145782_y();
      this.onGround = entity.field_70122_E;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.onGround = (this.id >> 31 & 1) == 1;
      this.id &= Integer.MAX_VALUE;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id & 2147483647 | (this.onGround ? Integer.MIN_VALUE : 0));
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity != null) {
         entity.field_70122_E = this.onGround;
      }
   }
}
