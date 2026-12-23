package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;

public class MessageUpdateStepHeight extends AbstractMessage<MessageUpdateStepHeight> {
   private int id;
   private float stepHeight;

   public MessageUpdateStepHeight() {
   }

   public MessageUpdateStepHeight(Entity entity, float height) {
      this.id = entity.func_145782_y();
      this.stepHeight = height;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.stepHeight = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeFloat(this.stepHeight);
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity != null) {
         entity.field_70138_W = this.stepHeight;
      }
   }
}
