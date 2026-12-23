package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.LivingEntity;

public class MessageApplyMotion extends AbstractMessage<MessageApplyMotion> {
   private double motionX;
   private double motionY;
   private double motionZ;

   public MessageApplyMotion() {
   }

   public MessageApplyMotion(double motX, double motY, double motZ) {
      this.motionX = motX;
      this.motionY = motY;
      this.motionZ = motZ;
   }

   public void fromBytes(ByteBuf buf) {
      this.motionX = buf.readFloat();
      this.motionY = buf.readFloat();
      this.motionZ = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeFloat((float)this.motionX);
      buf.writeFloat((float)this.motionY);
      buf.writeFloat((float)this.motionZ);
   }

   @Override
   public void receive() {
      LivingEntity entity = this.getPlayer();
      if (entity != null) {
         entity.motionX = entity.motionX + this.motionX;
         entity.motionY = entity.motionY + this.motionY;
         entity.motionZ = entity.motionZ + this.motionZ;
      }
   }
}
