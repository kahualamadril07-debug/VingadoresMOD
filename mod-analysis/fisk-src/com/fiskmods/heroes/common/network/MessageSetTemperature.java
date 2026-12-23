package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;

public class MessageSetTemperature extends AbstractMessage<MessageSetTemperature> {
   private int id;
   private float temperature;

   public MessageSetTemperature() {
   }

   public MessageSetTemperature(EntityLivingBase entity, float f) {
      this.id = entity.func_145782_y();
      this.temperature = f;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.temperature = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeFloat(this.temperature);
   }

   @Override
   public void receive() {
      EntityLivingBase entity = this.getEntity(EntityLivingBase.class, this.id);
      if (entity != null) {
         TemperatureHelper.setTemperature(entity, this.temperature);
      }
   }
}
