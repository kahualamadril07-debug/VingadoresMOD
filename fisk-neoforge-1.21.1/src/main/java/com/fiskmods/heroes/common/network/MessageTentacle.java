package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.entity.EntityTentacle;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.world.phys.Vec3;

/** Port fiel de MessageTentacle (1.7.10): ancora e sync de tentaculos (servidor -> cliente). */
public class MessageTentacle {
   public MessageTentacle() {
   }

   public static class Anchor extends AbstractMessage<MessageTentacle.Anchor> {
      private int id;
      private int anchorSide;
      private Vec3 anchorPoint;

      public Anchor() {
      }

      public Anchor(EntityTentacle entity, Vec3 vec3, int side) {
         this.id = entity.getId();
         this.anchorPoint = vec3;
         this.anchorSide = side;
      }

      public void fromBytes(ByteBuf buf) {
         int i = buf.readInt();
         this.id = i & 1073741823;
         this.anchorSide = buf.readByte();
         if ((i >>> 31 & 1) == 1) {
            this.anchorPoint = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
         }
      }

      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id & 1073741823 | (this.anchorPoint != null ? 1 : 0) << 31);
         buf.writeByte(this.anchorSide);
         if (this.anchorPoint != null) {
            buf.writeFloat((float) this.anchorPoint.x);
            buf.writeFloat((float) this.anchorPoint.y);
            buf.writeFloat((float) this.anchorPoint.z);
         }
      }

      @Override
      public void receive() {
         EntityTentacle entity = this.getEntity(EntityTentacle.class, this.id);
         if (entity != null) {
            entity.setAnchorPoint(this.anchorPoint, this.anchorSide);
         }
      }
   }

   public static class Sync extends AbstractMessage<MessageTentacle.Sync> {
      private int id;
      private byte[] data;

      public Sync() {
      }

      public Sync(EntityTentacle entity) {
         this.id = entity.getId();
         ByteBuf buf = Unpooled.buffer();
         entity.writeSyncData(buf);
         this.data = new byte[buf.readableBytes()];
         buf.readBytes(this.data);
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readInt();
         this.data = new byte[buf.readableBytes()];
         buf.readBytes(this.data);
      }

      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id);
         buf.writeBytes(this.data);
      }

      @Override
      public void receive() {
         EntityTentacle entity = this.getEntity(EntityTentacle.class, this.id);
         if (entity != null) {
            entity.readSyncData(Unpooled.copiedBuffer(this.data));
         }
      }
   }
}
