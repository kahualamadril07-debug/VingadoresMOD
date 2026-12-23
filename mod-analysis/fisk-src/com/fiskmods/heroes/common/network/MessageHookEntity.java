package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;

public class MessageHookEntity extends AbstractMessage<MessageHookEntity> {
   private int id;
   private int targetId;

   public MessageHookEntity() {
   }

   private MessageHookEntity(MessageHookEntity.IHookingEntity entity, Entity target) {
      this.id = ((Entity)entity).func_145782_y();
      this.targetId = target != null ? target.func_145782_y() : -1;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.targetId = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeInt(this.targetId);
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity instanceof MessageHookEntity.IHookingEntity) {
         ((MessageHookEntity.IHookingEntity)entity).hook(this.getEntity(Entity.class, this.targetId));
      }
   }

   public interface IHookingEntity {
      void hook(Entity var1);

      default void hookWithNotify(Entity entity) {
         if (!((Entity)this).field_70170_p.field_72995_K) {
            this.hook(entity);
            SHNetworkManager.wrapper.sendToDimension(new MessageHookEntity(this, entity), ((Entity)this).field_71093_bK);
         }
      }
   }
}
