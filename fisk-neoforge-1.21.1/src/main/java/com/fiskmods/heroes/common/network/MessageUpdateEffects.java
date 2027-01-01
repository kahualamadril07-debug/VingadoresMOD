package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageUpdateEffects (1.7.10): lista de efeitos ativos de uma entidade (servidor -> cliente). */
public class MessageUpdateEffects extends AbstractMessage<MessageUpdateEffects> {
   private int id;
   private List<StatusEffect> activeEffects;

   public MessageUpdateEffects() {
   }

   public MessageUpdateEffects(LivingEntity entity, List<StatusEffect> list) {
      this.id = entity.getId();
      this.activeEffects = list;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.activeEffects = new ArrayList<>();
      int count = buf.readByte();

      for (int j = 0; j < count; j++) {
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
