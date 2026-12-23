package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;

public class MessageAddArrowToEntity extends AbstractMessage<MessageAddArrowToEntity> {
   private int id;
   private int arrowId;

   public MessageAddArrowToEntity() {
   }

   public MessageAddArrowToEntity(EntityLivingBase entity, EntityTrickArrow arrow) {
      this.id = entity.func_145782_y();
      this.arrowId = arrow.func_145782_y();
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
   public void receive() {
      EntityLivingBase entity;
      EntityTrickArrow arrow;
      ArrowType type;
      if ((entity = this.getEntity(EntityLivingBase.class, this.id)) != null
         && (arrow = this.getEntity(EntityTrickArrow.class, this.arrowId)) != null
         && (type = ArrowType.getArrowById(arrow.getArrowId())) != null) {
         DataManager.addArrowToEntity(entity, type, arrow);
      }
   }
}
