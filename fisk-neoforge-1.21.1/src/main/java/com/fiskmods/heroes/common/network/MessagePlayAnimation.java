package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.common.data.var.Vars;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessagePlayAnimation (1.7.10): animacao de jogador (servidor -> cliente). */
public class MessagePlayAnimation extends AbstractMessage<MessagePlayAnimation> {
   private int id;
   private AnimationEntry entry;

   public MessagePlayAnimation() {
   }

   public MessagePlayAnimation(LivingEntity entity, AnimationEntry entry) {
      this.id = entity.getId();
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
      LivingEntity entity;
      if (this.entry != null && (entity = this.getEntity(LivingEntity.class, this.id)) != null && entity != this.getPlayer()) {
         Vars.PLAYER_ANIMATION.get(entity).add(this.entry);
      }
   }
}
