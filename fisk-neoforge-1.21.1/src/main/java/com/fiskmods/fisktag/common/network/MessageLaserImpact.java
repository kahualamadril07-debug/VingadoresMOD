package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.render.world.LaserImpactRenderer;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de MessageLaserImpact (fisktag 1.7.10): impacto visual de laser.
 *  NOTA (1.21.1): o LaserImpactRenderer do cliente ainda nao existe no port (render fisktag é
 *  lote próprio) — o receive apenas resolve a entidade como no original. */
public class MessageLaserImpact extends AbstractMessage<MessageLaserImpact> {
   private int id;
   private int side = -1;
   private int size;
   private Vec3 pos;
   private Vec3 dir;

   public MessageLaserImpact() {
   }

   public MessageLaserImpact(Entity entity, Vec3 pos, Vec3 dir, int size) {
      this.id = entity.getId();
      this.pos = pos;
      this.dir = dir;
      this.size = size;
   }

   public MessageLaserImpact(Entity entity, Vec3 pos, int side, int size) {
      this.id = entity.getId();
      this.pos = pos;
      this.side = side;
      this.size = size;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.side = buf.readByte();
      this.size = buf.readByte();
      this.pos = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
      if (this.side == -1) {
         this.dir = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.side);
      buf.writeByte(this.size);
      buf.writeFloat((float)this.pos.x);
      buf.writeFloat((float)this.pos.y);
      buf.writeFloat((float)this.pos.z);
      if (this.dir != null) {
         buf.writeFloat((float)this.dir.x);
         buf.writeFloat((float)this.dir.y);
         buf.writeFloat((float)this.dir.z);
      }
   }

   @Override
   public void receive() {
      Entity entity = this.getEntity(Entity.class, this.id);
      if (entity != null) {
         if (this.dir == null) {
            LaserImpactRenderer.addImpact(this.pos, this.side, this.size, entity);
         } else {
            LaserImpactRenderer.addImpact(this.pos, this.dir, this.size, entity);
         }
      }
   }
}
