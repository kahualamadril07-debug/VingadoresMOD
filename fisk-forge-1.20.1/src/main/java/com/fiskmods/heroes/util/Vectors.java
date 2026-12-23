package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import java.util.List;
import javax.vecmath.Point2d;
import javax.vecmath.Point3f;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel do Vectors (1.7.10) para 1.20.1 — mesma matematica. Como o Vec3
 * moderno e imutavel, as rotacoes usam as formulas EXATAS do 1.7.10.
 */
public class Vectors {
   public Vectors() {
   }

   /** Rotacao fiel ao Vec3.rotateAroundX do 1.7.10. */
   private static Vec3 rotX(Vec3 v, float angle) {
      float f1 = Mth.cos(angle);
      float f2 = Mth.sin(angle);
      double d0 = v.x;
      double d1 = v.y * f1 + v.z * f2;
      double d2 = v.z * f1 - v.y * f2;
      return new Vec3(d0, d1, d2);
   }

   /** Rotacao fiel ao Vec3.rotateAroundY do 1.7.10. */
   private static Vec3 rotY(Vec3 v, float angle) {
      float f1 = Mth.cos(angle);
      float f2 = Mth.sin(angle);
      double d0 = v.x * f1 + v.z * f2;
      double d1 = v.y;
      double d2 = v.z * f1 - v.x * f2;
      return new Vec3(d0, d1, d2);
   }

   public static Vec3 getOffsetCoords(LivingEntity entity, double xOffset, double yOffset, double zOffset, float partialTicks) {
      Vec3 offset = new Vec3(xOffset, yOffset, zOffset);
      offset = rotX(offset, -(entity.getXRot() + (entity.getXRot() - entity.xRotO) * partialTicks) * (float) Math.PI / 180.0F);
      offset = rotY(offset, -(entity.getYRot() - (entity.getYRot() - entity.yRotO) * partialTicks) * (float) Math.PI / 180.0F);
      return partialTicks == 1.0F
         ? new Vec3(
            entity.getX() + offset.x,
            entity.getY() + getOffset(entity) + offset.y,
            entity.getZ() + offset.z
         )
         : entity.getPosition(partialTicks).add(offset.x, offset.y + getOffset(entity), offset.z);
   }

   public static Vec3 getOffsetCoords(LivingEntity entity, double xOffset, double yOffset, double zOffset) {
      return getOffsetCoords(entity, xOffset, yOffset, zOffset, 1.0F);
   }

   public static Vec3 getYawOffset(LivingEntity entity, double xOffset, double yOffset, double zOffset, float partialTicks) {
      Vec3 offset = new Vec3(xOffset, yOffset, zOffset);
      offset = rotY(offset, -(entity.getYRot() - (entity.getYRot() - entity.yRotO) * partialTicks) * (float) Math.PI / 180.0F);
      return partialTicks == 1.0F
         ? new Vec3(
            entity.getX() + offset.x,
            entity.getY() + getOffset(entity) + offset.y,
            entity.getZ() + offset.z
         )
         : entity.getPosition(partialTicks).add(offset.x, offset.y + getOffset(entity), offset.z);
   }

   public static Vec3 getYawOffset(LivingEntity entity, double xOffset, double yOffset, double zOffset) {
      return getYawOffset(entity, xOffset, yOffset, zOffset, 1.0F);
   }

   public static Vec3 copy(Vec3 vec3) {
      return new Vec3(vec3.x, vec3.y, vec3.z);
   }

   /**
    * No 1.7.10 copiava os campos de `from` para dentro de `to` (Vec3 mutavel).
    * No 1.20.1 o Vec3 e imutavel: o retorno deve ser usado no lugar de `to`.
    */
   public static Vec3 copyFrom(Vec3 from, Vec3 to) {
      return from;
   }

   public static Vec3 add(Vec3 vec3, Vec3 vec31) {
      return new Vec3(vec3.x + vec31.x, vec3.y + vec31.y, vec3.z + vec31.z);
   }

   public static Vec3 multiply(Vec3 vec3, Vec3 vec31) {
      return new Vec3(vec3.x * vec31.x, vec3.y * vec31.y, vec3.z * vec31.z);
   }

   public static Vec3 multiply(Vec3 vec3, double factor) {
      return multiply(vec3, new Vec3(factor, factor, factor));
   }

   public static Vec3 interpolate(Vec3 vec3, Vec3 vec31, double factor) {
      return add(multiply(vec3, factor), multiply(vec31, 1.0 - factor));
   }

   public static Vec3 interpolateD(Vec3 vec3, Vec3 vec31, double distance) {
      return interpolate(vec3, vec31, Math.min(distance / vec3.distanceTo(vec31), 1.0));
   }

   public static Vec3 fromPitchYaw(float pitch, float yaw) {
      float f1 = Mth.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.cos(-pitch * (float) (Math.PI / 180.0));
      float f4 = Mth.sin(-pitch * (float) (Math.PI / 180.0));
      return new Vec3(f2 * f3, f4, f1 * f3);
   }

   public static Vec3 rotateAroundX(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.x;
      double d1 = vec3.y * f1 + vec3.z * f2;
      double d2 = vec3.z * f1 - vec3.y * f2;
      return new Vec3(d0, d1, d2);
   }

   public static Vec3 rotateAroundY(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.x * f1 + vec3.z * f2;
      double d1 = vec3.y;
      double d2 = vec3.z * f1 - vec3.x * f2;
      return new Vec3(d0, d1, d2);
   }

   public static Vec3 rotateAroundZ(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.x * f1 + vec3.y * f2;
      double d1 = vec3.y * f1 - vec3.x * f2;
      double d2 = vec3.z;
      return new Vec3(d0, d1, d2);
   }

   public static Vec3 centerOf(Entity entity) {
      return new Vec3(entity.getX(), entity.getBoundingBox().minY + entity.getBbHeight() / 2.0F, entity.getZ());
   }

   public static boolean equal(Vec3 vec3, Vec3 vec31) {
      if (vec3 == vec31) {
         return true;
      } else {
         return vec3 != null && vec31 != null
            ? vec3.x == vec31.x && vec3.y == vec31.y && vec3.z == vec31.z
            : false;
      }
   }

   public static Vec3 getPosition(Entity entity) {
      return new Vec3(entity.getX(), entity.getY(), entity.getZ());
   }

   public static Vec3 getPosition(Entity entity, float partialTicks) {
      if (partialTicks == 1.0F) {
         return getPosition(entity);
      }

      double d0 = entity.xo + (entity.getX() - entity.xo) * partialTicks;
      double d1 = entity.yo + (entity.getY() - entity.yo) * partialTicks;
      double d2 = entity.zo + (entity.getZ() - entity.zo) * partialTicks;
      return new Vec3(d0, d1, d2);
   }

   public static double getOffset(LivingEntity entity) {
      // PORT-PENDENTE(fase 5): caso EntitySpellDuplicate com dono jogador -> 1.62F
      double yOffset = entity.getEyeHeight();
      if (entity.level().isClientSide && entity instanceof Player) {
         // 1.7.10: Player.getDefaultEyeHeight() retornava 1.62F (constante)
         yOffset -= 1.62F;
         if (!FiskHeroes.proxy.isClientPlayer(entity)) {
            yOffset += 1.62F;
         }
      }

      return yOffset;
   }

   public static Vec3 getSideCoordsRenderYawOffset(LivingEntity entity, double amount, boolean side) {
      return getSideCoordsRenderYawOffset(entity, amount, side ? -90 : 90);
   }

   public static Vec3 getSideCoordsRenderYawOffset(LivingEntity entity, double amount, int side) {
      float pitch = 0.0F;
      float yaw = entity.yBodyRot + side;
      float f3 = Mth.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = Mth.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -Mth.cos(-pitch * (float) (Math.PI / 180.0));
      float yScale = Mth.sin(-pitch * (float) (Math.PI / 180.0));
      float xScale = f4 * f5;
      float zScale = f3 * f5;
      return new Vec3(entity.getX(), entity.getY() + getOffset(entity), entity.getZ())
         .add(xScale * amount, yScale * amount, zScale * amount);
   }

   public static Vec3 getFrontCoordsRenderYawOffset(LivingEntity entity, double amount, boolean applyPitch) {
      float pitch = applyPitch ? entity.getXRot() : 0.0F;
      float yaw = entity.yBodyRot;
      float f3 = Mth.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = Mth.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -Mth.cos(-pitch * (float) (Math.PI / 180.0));
      float yScale = Mth.sin(-pitch * (float) (Math.PI / 180.0));
      float xScale = f4 * f5;
      float zScale = f3 * f5;
      return new Vec3(entity.getX(), entity.getY() + getOffset(entity), entity.getZ())
         .add(xScale * amount, yScale * amount, zScale * amount);
   }

   public static <T extends Entity> List<T> getEntitiesNear(Class<T> type, Level world, double x, double y, double z, double radius) {
      return world.getEntitiesOfClass(type, new AABB(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
   }

   public static Vec3 create(float... array) {
      return new Vec3(array[0], array[1], array[2]);
   }

   public static Vec3 computeNormals(Vec3... v) {
      return v[2].subtract(v[1]).cross(v[0].subtract(v[1])).normalize();
   }

   public static Point2d xz(Vec3 v) {
      return new Point2d(v.x, v.z);
   }

   public static Point2d yx(Vec3 v) {
      return new Point2d(v.y, v.x);
   }

   public static Point2d yz(Vec3 v) {
      return new Point2d(v.y, v.z);
   }

   public static Vec3 bez(Vec3 a, Vec3 b, Vec3 c, float t) {
      Point2d xz = bez(xz(a), xz(b), xz(c), t);
      Point2d yx = bez(yx(a), yx(b), yx(c), t);
      Point2d yz = bez(yz(a), yz(b), yz(c), t);
      return new Vec3(xz.x, (yx.x + yz.x) / 2.0, xz.y);
   }

   public static Point2d bez(Point2d a, Point2d b, Point2d c, float t) {
      Point2d ab = lerp(a, b, t);
      Point2d bc = lerp(b, c, t);
      return lerp(ab, bc, t);
   }

   public static Point2d lerp(Point2d a, Point2d b, float t) {
      return new Point2d(FiskMath.lerp(a.x, b.x, t), FiskMath.lerp(a.y, b.y, t));
   }

   public static Point2d avg(Point2d a, Point2d b) {
      return new Point2d((a.x + b.x) / 2.0, (a.y + b.y) / 2.0);
   }

   public static Point3f avg(Point3f a, Point3f b) {
      return new Point3f((a.x + b.x) / 2.0F, (a.y + b.y) / 2.0F, (a.z + b.z) / 2.0F);
   }

   public static Point3f normalize(Point3f p) {
      float f = (float)Math.sqrt(p.x * p.x + p.y * p.y + p.z * p.z);
      return f < 1.0E-4F ? new Point3f() : new Point3f(p.x / f, p.y / f, p.z / f);
   }

   public static Point3f subtract(Point3f a, Point3f b) {
      return new Point3f(a.x - b.x, a.y - b.y, a.z - b.z);
   }

   public static Point3f crossProduct(Point3f a, Point3f b) {
      return new Point3f(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x);
   }

   public static Point3f computeNormals(Point3f... v) {
      return normalize(crossProduct(subtract(v[2], v[1]), subtract(v[0], v[1])));
   }

   public static Point3f interpolate(Point3f a, Point3f b, float f) {
      return new Point3f(FiskMath.lerp(a.x, b.x, f), FiskMath.lerp(a.y, b.y, f), FiskMath.lerp(a.z, b.z, f));
   }

   public static Vec3 fromPoint(Point3f p) {
      return new Vec3(p.x, p.y, p.z);
   }

   public static AABB aabb(Vec3 a, Vec3 b) {
      AABB aabb = new AABB(a.x, a.y, a.z, a.x, a.y, a.z);
      return aabb.expandTowards(b.x - a.x, b.y - a.y, b.z - a.z);
   }

   public static Vec3 nearestPointOnLine(Vec3 start, Vec3 end, Vec3 p) {
      Vec3 line = end.subtract(start);
      double length = line.length();
      line = line.normalize();
      return add(start, multiply(line, Mth.clamp(p.subtract(start).dot(line), 0.0, length)));
   }
}
