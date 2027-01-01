package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;

/** Port fiel de MessageHookEntity (1.7.10): gancho/hook de entidades (servidor -> cliente). */
public class MessageHookEntity extends AbstractMessage<MessageHookEntity> {
   private int id;
   private int targetId;

   public MessageHookEntity() {
   }

   private MessageHookEntity(IHookingEntity entity, Entity target) {
      this.id = ((Entity) entity).getId();
      this.targetId = target != null ? target.getId() : -1;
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
      if (entity instanceof IHookingEntity) {
         ((IHookingEntity) entity).hook(this.getEntity(Entity.class, this.targetId));
      }
   }

   public interface IHookingEntity {
      void hook(Entity var1);

      default void hookWithNotify(Entity entity) {
         if (!((Entity) this).level().isClientSide()) {
            this.hook(entity);
            SHNetworkManager.wrapper.sendToDimension(new MessageHookEntity(this, entity), ((Entity) this).level().dimension());
         }
      }
   }
}
