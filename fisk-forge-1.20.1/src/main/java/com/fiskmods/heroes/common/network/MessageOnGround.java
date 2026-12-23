package com.fiskmods.heroes.common.network;

import net.minecraft.world.entity.Entity;

public class MessageOnGround extends AbstractMessage<MessageOnGround> {
   private int id;
   private boolean onGround;

   public MessageOnGround() {
   }

   public MessageOnGround(Entity entity) {
      this.id = entity.getId();
      this.onGround = entity.onGround();
   }

   public void fromBytes(net.minecraft.network.FriendlyByteBuf buf) {
      this.id = buf.readInt();
      this.onGround = (this.id >> 31 & 1) == 1;
      this.id &= Integer.MAX_VALUE;
   }

   public void toBytes(net.minecraft.network.FriendlyByteBuf buf) {
      buf.writeInt(this.id & 2147483647 | (this.onGround ? Integer.MIN_VALUE : 0));
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity != null) {
         entity.setOnGround(this.onGround);
      }
   }
}
