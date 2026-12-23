package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.projectile.ProjectileTrail;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.Vectors;
import io.netty.buffer.ByteBuf;
import javax.vecmath.Point3f;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class MessageProjectile {
   public MessageProjectile() {
   }

   public static class Cast extends AbstractMessage<MessageProjectile.Cast> {
      private short id;
      private int shooter = -1;
      private Vec3 origin;
      private ProjectileTarget target;
      private double duration;
      private double drop;
      private double radius;
      private int trailLength;
      private boolean piercing;
      private ProjectileRenderType renderType;
      private byte[] data;

      public Cast() {
      }

      public Cast(short id, ProjectileRay ray, ProjectileRenderType renderType, byte[] data) {
         this.id = id;
         this.origin = ray.getOrigin();
         this.target = ray.getTarget();
         this.duration = ray.getDuration();
         this.renderType = renderType;
         this.drop = ray.getDrop();
         this.radius = ray.getRadius();
         this.trailLength = ray.getTrailLength();
         this.piercing = ray.isPiercing();
         this.data = data;
         if (ray.getShooter() != null) {
            this.shooter = ray.getShooter().func_145782_y();
         }
      }

      @Override
      public void receive() {
         World world = this.getWorld();
         ProjectileTracker tracker = ProjectileTracker.get(world);
         ProjectileRay ray = new ProjectileRay(
            this.getEntity(Entity.class, this.shooter), this.origin, this.target, world.func_82737_E(), this.duration, this.drop, this.radius
         );
         ray.setTrailLength(this.trailLength);
         ray.setPiercing(this.piercing);
         tracker.add(new TrackingProjectile(this.id, ray, this.renderType, this.data));
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readShort();
         this.shooter = buf.readInt();
         this.origin = Vec3.func_72443_a(buf.readDouble(), buf.readDouble(), buf.readDouble());
         this.target = new ProjectileTarget(
            this.origin.func_72441_c(buf.readFloat(), buf.readFloat(), buf.readFloat()), BlockPos.fromBytes(buf), buf.readByte()
         );
         this.duration = buf.readFloat();
         this.drop = buf.readFloat();
         this.radius = buf.readFloat();
         this.trailLength = buf.readByte() & 255;
         this.piercing = buf.readBoolean();
         this.renderType = ProjectileRenderType.deserialize(buf);
         this.data = new byte[buf.readableBytes()];
         buf.readBytes(this.data);
      }

      public void toBytes(ByteBuf buf) {
         buf.writeShort(this.id);
         buf.writeInt(this.shooter);
         buf.writeDouble(this.origin.field_72450_a);
         buf.writeDouble(this.origin.field_72448_b);
         buf.writeDouble(this.origin.field_72449_c);
         buf.writeFloat((float)(this.target.field_72450_a - this.origin.field_72450_a));
         buf.writeFloat((float)(this.target.field_72448_b - this.origin.field_72448_b));
         buf.writeFloat((float)(this.target.field_72449_c - this.origin.field_72449_c));
         BlockPos.toBytes(buf, this.target.blockPos);
         buf.writeByte(this.target.sideHit);
         buf.writeFloat((float)this.duration);
         buf.writeFloat((float)this.drop);
         buf.writeFloat((float)this.radius);
         buf.writeByte(this.trailLength);
         buf.writeBoolean(this.piercing);
         this.renderType.serialize(buf);
         buf.writeBytes(this.data);
      }
   }

   public static class Discard extends AbstractMessage<MessageProjectile.Discard> {
      private short id;

      public Discard() {
      }

      public Discard(short id) {
         this.id = id;
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readShort();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeShort(this.id);
      }

      @Override
      public void receive() {
         ProjectileTracker.get(this.getWorld()).discard(this.id);
      }
   }

   public static class Execute extends AbstractMessage<MessageProjectile.Execute> {
      private int id;
      private Vec3 src;
      private Vec3 dst;

      public Execute() {
      }

      public Execute(Entity entity, Vec3 src, Vec3 dst) {
         this.id = entity != null ? entity.func_145782_y() : -1;
         this.src = src;
         this.dst = dst;
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readInt();
         this.src = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.dst = Vec3.func_72443_a(buf.readFloat(), buf.readFloat(), buf.readFloat());
      }

      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id);
         buf.writeFloat((float)this.src.field_72450_a);
         buf.writeFloat((float)this.src.field_72448_b);
         buf.writeFloat((float)this.src.field_72449_c);
         buf.writeFloat((float)this.dst.field_72450_a);
         buf.writeFloat((float)this.dst.field_72448_b);
         buf.writeFloat((float)this.dst.field_72449_c);
      }

      @Override
      public void receive() {
         ProjectileTracker tracker = ProjectileTracker.get(this.getWorld());
         AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(
            this.src.field_72450_a, this.src.field_72448_b, this.src.field_72449_c, this.dst.field_72450_a, this.dst.field_72448_b, this.dst.field_72449_c
         );
         Vec3 src1 = this.src;
         Vec3 dst1 = this.src;
         Vec3 v = this.dst.func_72444_a(this.src);
         Vec3 n = v.func_72432_b();
         Matrix m = new Matrix();
         float yaw = (float)(Math.atan2(v.field_72449_c, v.field_72450_a) * 180.0 / Math.PI) - 90.0F;
         float pitch = (float)(
            -(Math.atan2(v.field_72448_b, Math.sqrt(v.field_72450_a * v.field_72450_a + v.field_72449_c * v.field_72449_c)) * 180.0 / Math.PI)
         );
         float[][] afloat = new float[][]{{-1.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}, {-1.0F, 0.0F}};
         float w = 0.075F;
         m.rotate(-yaw, 0.0, 1.0, 0.0);
         m.rotate(pitch, 1.0, 0.0, 0.0);

         while (dst1.func_72438_d(this.dst) > 0.0) {
            dst1 = Vectors.add(src1, n);
            if (!aabb.func_72318_a(dst1)) {
               dst1 = this.dst;
            }

            Point3f[][] vertices = new Point3f[4][4];
            float f = (float)src1.func_72438_d(dst1);

            for (int i = 0; i < 4; i++) {
               for (int j = 0; j < 4; j++) {
                  m.push();
                  m.translate(afloat[j][0] * w, w, afloat[j][1] * f);
                  vertices[i][j] = m.getTranslation();
                  m.pop();
               }

               m.rotate(90.0, 0.0, 0.0, 1.0);
            }

            tracker.add(new ProjectileTrail(src1, dst1, vertices, 5));
            src1 = dst1;
         }
      }
   }
}
