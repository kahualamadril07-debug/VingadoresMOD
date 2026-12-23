package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;

public class MessagePlayAnimation extends AbstractMessage<MessagePlayAnimation> {
   private int id;
   private AnimationEntry entry;

   public MessagePlayAnimation() {
   }

   public MessagePlayAnimation(EntityLivingBase entity, AnimationEntry entry) {
      this.id = entity.func_145782_y();
      this.entry = entry;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.entry = AnimationEntry.fromBytes(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      AnimationEntry.toBytes(this.entry, buf);
   }

   @Override
   public void receive() {
      EntityLivingBase entity;
      if (this.entry != null && (entity = this.getEntity(EntityLivingBase.class, this.id)) != null && entity != this.getPlayer()) {
         Vars.PLAYER_ANIMATION.get(entity).add(this.entry);
      }
   }
}
