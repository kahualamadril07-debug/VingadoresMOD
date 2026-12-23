package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.util.SHHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class MessageKnockback extends AbstractMessage<MessageKnockback> {
   private int id;
   private int attackerId;
   private float amount;

   public MessageKnockback() {
   }

   public MessageKnockback(EntityLivingBase entity, Entity attacker, float f) {
      this.id = entity.func_145782_y();
      this.attackerId = attacker.func_145782_y();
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
      EntityLivingBase entity;
      EntityLivingBase attacker;
      if ((entity = this.getEntity(EntityLivingBase.class, this.id)) != null && (attacker = this.getEntity(EntityLivingBase.class, this.attackerId)) != null) {
         SHHelper.knockbackWithoutNotify(entity, attacker, this.amount);
      }
   }
}
