package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.entity.LivingEntity;

public class MessageUpdateEffects extends AbstractMessage<MessageUpdateEffects> {
   private int id;
   private List<StatusEffect> activeEffects;

   public MessageUpdateEffects() {
   }

   public MessageUpdateEffects(LivingEntity entity, List<StatusEffect> list) {
      this.id = entity.getEntityId();
      this.activeEffects = list;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.activeEffects = new ArrayList<>();
      int i = buf.readByte();

      for (int j = 0; j < i; j++) {
         StatusEffect effect = StatusEffect.fromBytes(buf);
         if (effect != null) {
            this.activeEffects.add(effect);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.activeEffects.size());

      for (StatusEffect effect : this.activeEffects) {
         effect.toBytes(buf);
      }
   }

   @Override
   public void receive() {
      LivingEntity entity = this.getEntity(LivingEntity.class, this.id);
      if (entity != null) {
         SHEntityData.getData(entity).activeEffects = this.activeEffects;
         if (!this.activeEffects.isEmpty()) {
            Collections.sort(this.activeEffects);
         }
      }
   }
}
