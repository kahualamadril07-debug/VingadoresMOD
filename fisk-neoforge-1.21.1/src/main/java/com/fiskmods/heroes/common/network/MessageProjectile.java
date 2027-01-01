package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.ProjectileTracker;
import com.fiskmods.heroes.common.projectile.ProjectileTrail;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.fiskmods.heroes.util.Vectors;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Port fiel de MessageProjectile (1.7.10): Cast/Discard/Execute de projeteis (servidor -> cliente). */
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
            this.shooter = ray.getShooter().getId();
         }
      }

      @Override
      public void receive() {
         Level world = this.getWorld();
         ProjectileTracker tracker = ProjectileTracker.get(world);
         ProjectileRay ray = new ProjectileRay(
            this.getEntity(Entity.class, this.shooter), this.origin, this.target, world.getGameTime(), this.duration, this.drop, this.radius
         );
         ray.setTrailLength(this.trailLength);
         ray.setPiercing(this.piercing);
         tracker.add(new TrackingProjectile(this.id, ray, this.renderType, this.data));
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readShort();
         this.shooter = buf.readInt();
         this.origin = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
         this.target = new ProjectileTarget(
            this.origin.add(buf.readFloat(), buf.readFloat(), buf.readFloat()), BlockPos.fromBytes(buf), buf.readByte()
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
         buf.writeDouble(this.origin.x);
         buf.writeDouble(this.origin.y);
         buf.writeDouble(this.origin.z);
         buf.writeFloat((float) (this.target.x - this.origin.x));
         buf.writeFloat((float) (this.target.y - this.origin.y));
         buf.writeFloat((float) (this.target.z - this.origin.z));
         BlockPos.toBytes(buf, this.target.blockPos);
         buf.writeByte(this.target.sideHit);
         buf.writeFloat((float) this.duration);
         buf.writeFloat((float) this.drop);
         buf.writeFloat((float) this.radius);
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
         this.id = entity != null ? entity.getId() : -1;
         this.src = src;
         this.dst = dst;
      }

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readInt();
         this.src = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
         this.dst = new Vec3(buf.readFloat(), buf.readFloat(), buf.readFloat());
      }

      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id);
         buf.writeFloat((float) this.src.x);
         buf.writeFloat((float) this.src.y);
         buf.writeFloat((float) this.src.z);
         buf.writeFloat((float) this.dst.x);
         buf.writeFloat((float) this.dst.y);
         buf.writeFloat((float) this.dst.z);
      }

      @Override
      public void receive() {
         ProjectileTracker tracker = ProjectileTracker.get(this.getWorld());
         AABB aabb = new AABB(this.src.x, this.src.y, this.src.z, this.dst.x, this.dst.y, this.dst.z);
         Vec3 src1 = this.src;
         Vec3 dst1 = this.src;
         Vec3 v = this.dst.subtract(this.src);
         Vec3 n = v.normalize();
         Matrix m = new Matrix();
         float yaw = (float) (Math.atan2(v.z, v.x) * 180.0 / Math.PI) - 90.0F;
         float pitch = (float) (-(Math.atan2(v.y, Math.sqrt(v.x * v.x + v.z * v.z)) * 180.0 / Math.PI));
         float[][] afloat = new float[][]{{-1.0F, 1.0F}, {1.0F, 1.0F}, {1.0F, 0.0F}, {-1.0F, 0.0F}};
         float w = 0.075F;
         m.rotate(-yaw, 0.0, 1.0, 0.0);
         m.rotate(pitch, 1.0, 0.0, 0.0);

         while (dst1.distanceTo(this.dst) > 0.0) {
            dst1 = Vectors.add(src1, n);
            if (!aabb.contains(dst1)) {
               dst1 = this.dst;
            }

            Point3f[][] vertices = new Point3f[4][4];
            float f = (float) src1.distanceTo(dst1);

            for (int i = 0; i < 4; i++) {
               for (int j = 0; j < 4; j++) {
                  m.push();
                  m.translate(afloat[j][0] * w, w, afloat[j][1] * f);
                  org.joml.Vector3f t = m.getTranslation();
                  vertices[i][j] = new Point3f(t.x, t.y, t.z);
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
