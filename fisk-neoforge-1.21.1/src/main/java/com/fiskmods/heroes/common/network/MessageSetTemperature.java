package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.util.TemperatureHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageSetTemperature (1.7.10): temperatura sincronizada (servidor -> cliente). */
public class MessageSetTemperature extends AbstractMessage<MessageSetTemperature> {
   private int id;
   private float temperature;

   public MessageSetTemperature() {
   }

   public MessageSetTemperature(LivingEntity entity, float f) {
      this.id = entity.getId();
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
      LivingEntity entity = this.getEntity(LivingEntity.class, this.id);
      if (entity != null) {
         TemperatureHelper.setTemperature(entity, this.temperature);
      }
   }
}
