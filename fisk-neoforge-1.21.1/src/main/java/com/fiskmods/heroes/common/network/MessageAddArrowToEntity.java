package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageAddArrowToEntity (1.7.10): flecha cravada na entidade (servidor -> cliente). */
public class MessageAddArrowToEntity extends AbstractMessage<MessageAddArrowToEntity> {
   private int id;
   private int arrowId;

   public MessageAddArrowToEntity() {
   }

   public MessageAddArrowToEntity(LivingEntity entity, EntityTrickArrow arrow) {
      this.id = entity.getId();
      this.arrowId = arrow.getId();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.arrowId = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeInt(this.arrowId);
   }

   @Override
   @SuppressWarnings("unchecked")
   public void receive() {
      LivingEntity entity;
      EntityTrickArrow arrow;
      ArrowType<EntityTrickArrow> type;
      if ((entity = this.getEntity(LivingEntity.class, this.id)) != null
         && (arrow = this.getEntity(EntityTrickArrow.class, this.arrowId)) != null
         && (type = ArrowType.getArrowById(arrow.getArrowId())) != null) {
         DataManager.addArrowToEntity(entity, type, arrow);
      }
   }
}
