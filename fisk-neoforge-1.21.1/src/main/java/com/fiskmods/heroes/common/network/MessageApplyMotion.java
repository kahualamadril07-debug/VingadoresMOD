package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageApplyMotion (1.7.10): empurrao de movimento (servidor -> cliente). */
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
      buf.writeFloat((float) this.motionX);
      buf.writeFloat((float) this.motionY);
      buf.writeFloat((float) this.motionZ);
   }

   @Override
   public void receive() {
      Player entity = this.getPlayer();
      if (entity != null) {
         entity.setDeltaMovement(
            entity.getDeltaMovement().x + this.motionX,
            entity.getDeltaMovement().y + this.motionY,
            entity.getDeltaMovement().z + this.motionZ
         );
      }
   }
}
