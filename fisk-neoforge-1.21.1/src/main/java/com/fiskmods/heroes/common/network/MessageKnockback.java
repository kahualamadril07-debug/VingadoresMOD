package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.util.SHHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageKnockback (1.7.10): knockback visual sincronizado (servidor -> cliente). */
public class MessageKnockback extends AbstractMessage<MessageKnockback> {
   private int id;
   private int attackerId;
   private float amount;

   public MessageKnockback() {
   }

   public MessageKnockback(LivingEntity entity, Entity attacker, float f) {
      this.id = entity.getId();
      this.attackerId = attacker.getId();
      this.amount = f;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.attackerId = buf.readInt();
      this.amount = buf.readFloat();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeInt(this.attackerId);
      buf.writeFloat(this.amount);
   }

   @Override
   public void receive() {
      LivingEntity entity;
      LivingEntity attacker;
      if ((entity = this.getEntity(LivingEntity.class, this.id)) != null && (attacker = this.getEntity(LivingEntity.class, this.attackerId)) != null) {
         SHHelper.knockbackWithoutNotify(entity, attacker, this.amount);
      }
   }
}
