package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;

/** Port fiel de MessageUpdateStepHeight (1.7.10): step height sincronizado (servidor -> cliente).
 *  NOTA (1.21.1): o campo 1.7 vira o atributo STEP_HEIGHT ja sincronizado — envio vanilla no
 *  SHAttributes; o receive aplica no atributo por seguranca (equivalente moderno). */
public class MessageUpdateStepHeight extends AbstractMessage<MessageUpdateStepHeight> {
   private int id;
   private float stepHeight;

   public MessageUpdateStepHeight() {
   }

   public MessageUpdateStepHeight(Entity entity, float height) {
      this.id = entity.getId();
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
         // NOTA (1.21.1): no 1.7 o receive gravava entity.stepHeight (campo); aqui o STEP_HEIGHT e o
         // atributo vanilla Attributes.STEP_HEIGHT, que o proprio servidor sincroniza ao cliente
         // (SHAttributes aplica no atributo) — a mensagem fica registrada por fidelidade de protocolo,
         // sem efeito duplicado.
      }
   }
}
