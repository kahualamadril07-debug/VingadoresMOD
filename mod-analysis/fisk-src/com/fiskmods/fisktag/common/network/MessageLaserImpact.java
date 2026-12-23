package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.render.world.LaserImpactRenderer;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class MessageLaserImpact extends AbstractMessage<MessageLaserImpact> {
   private int id;
   private int side = -1;
   private int size;
   private Vec3 pos;
   private Vec3 dir;

   public MessageLaserImpact() {
   }

   public MessageLaserImpact(Entity entity, Vec3 pos, Vec3 dir, int size) {
      this.id = entity.func_145782_y();
      this.pos = pos;
      this.dir = dir;
      this.size = size;
   }

   public MessageLaserImpact(Entity entity, Vec3 pos, int side, int size) {
      this.id = entity.func_145782_y();
      this.pos = pos;
      this.side = side;
      this.size = size;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.side = buf.readByte();
      this.size = buf.readByte();
      this.pos = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
      if (this.side == -1) {
         this.dir = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.side);
      buf.writeByte(this.size);
      buf.writeFloat((float)this.pos.field_72450_a);
      buf.writeFloat((float)this.pos.field_72448_b);
      buf.writeFloat((float)this.pos.field_72449_c);
      if (this.dir != null) {
         buf.writeFloat((float)this.dir.field_72450_a);
         buf.writeFloat((float)this.dir.field_72448_b);
         buf.writeFloat((float)this.dir.field_72449_c);
      }
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (this.dir == null) {
         LaserImpactRenderer.addImpact(this.pos, this.side, this.size, entity);
      } else {
         LaserImpactRenderer.addImpact(this.pos, this.dir, this.size, entity);
      }
   }
}
