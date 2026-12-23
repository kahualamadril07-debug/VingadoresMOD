package com.fiskmods.heroes.util;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import java.util.List;
import javax.vecmath.Point2d;
import javax.vecmath.Point3f;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class Vectors {
   public Vectors() {
   }

   public static Vec3 getOffsetCoords(EntityLivingBase entity, double xOffset, double yOffset, double zOffset, float partialTicks) {
      Vec3 offset = Vec3.func_72443_a(xOffset, yOffset, zOffset);
      offset.func_72440_a(-(entity.field_70125_A + (entity.field_70125_A - entity.field_70127_C) * partialTicks) * (float) Math.PI / 180.0F);
      offset.func_72442_b(-(entity.field_70177_z - (entity.field_70177_z - entity.field_70126_B) * partialTicks) * (float) Math.PI / 180.0F);
      return partialTicks == 1.0F
         ? Vec3.func_72443_a(
            entity.field_70165_t + offset.field_72450_a,
            entity.field_70163_u + getOffset(entity) + offset.field_72448_b,
            entity.field_70161_v + offset.field_72449_c
         )
         : entity.func_70666_h(partialTicks).func_72441_c(offset.field_72450_a, offset.field_72448_b + getOffset(entity), offset.field_72449_c);
   }

   public static Vec3 getOffsetCoords(EntityLivingBase entity, double xOffset, double yOffset, double zOffset) {
      return getOffsetCoords(entity, xOffset, yOffset, zOffset, 1.0F);
   }

   public static Vec3 getYawOffset(EntityLivingBase entity, double xOffset, double yOffset, double zOffset, float partialTicks) {
      Vec3 offset = Vec3.func_72443_a(xOffset, yOffset, zOffset);
      offset.func_72442_b(-(entity.field_70177_z - (entity.field_70177_z - entity.field_70126_B) * partialTicks) * (float) Math.PI / 180.0F);
      return partialTicks == 1.0F
         ? Vec3.func_72443_a(
            entity.field_70165_t + offset.field_72450_a,
            entity.field_70163_u + getOffset(entity) + offset.field_72448_b,
            entity.field_70161_v + offset.field_72449_c
         )
         : entity.func_70666_h(partialTicks).func_72441_c(offset.field_72450_a, offset.field_72448_b + getOffset(entity), offset.field_72449_c);
   }

   public static Vec3 getYawOffset(EntityLivingBase entity, double xOffset, double yOffset, double zOffset) {
      return getYawOffset(entity, xOffset, yOffset, zOffset, 1.0F);
   }

   public static Vec3 copy(Vec3 vec3) {
      return Vec3.func_72443_a(vec3.field_72450_a, vec3.field_72448_b, vec3.field_72449_c);
   }

   public static Vec3 copyFrom(Vec3 from, Vec3 to) {
      to.field_72450_a = from.field_72450_a;
      to.field_72448_b = from.field_72448_b;
      to.field_72449_c = from.field_72449_c;
      return to;
   }

   public static Vec3 add(Vec3 vec3, Vec3 vec31) {
      return Vec3.func_72443_a(vec3.field_72450_a + vec31.field_72450_a, vec3.field_72448_b + vec31.field_72448_b, vec3.field_72449_c + vec31.field_72449_c);
   }

   public static Vec3 multiply(Vec3 vec3, Vec3 vec31) {
      return Vec3.func_72443_a(vec3.field_72450_a * vec31.field_72450_a, vec3.field_72448_b * vec31.field_72448_b, vec3.field_72449_c * vec31.field_72449_c);
   }

   public static Vec3 multiply(Vec3 vec3, double factor) {
      return multiply(vec3, Vec3.func_72443_a(factor, factor, factor));
   }

   public static Vec3 interpolate(Vec3 vec3, Vec3 vec31, double factor) {
      return add(multiply(vec3, factor), multiply(vec31, 1.0 - factor));
   }

   public static Vec3 interpolateD(Vec3 vec3, Vec3 vec31, double distance) {
      return interpolate(vec3, vec31, Math.min(distance / vec3.func_72438_d(vec31), 1.0));
   }

   public static Vec3 fromPitchYaw(float pitch, float yaw) {
      float f1 = MathHelper.func_76134_b(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = MathHelper.func_76126_a(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -MathHelper.func_76134_b(-pitch * (float) (Math.PI / 180.0));
      float f4 = MathHelper.func_76126_a(-pitch * (float) (Math.PI / 180.0));
      return Vec3.func_72443_a(f2 * f3, f4, f1 * f3);
   }

   public static Vec3 rotateAroundX(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.field_72450_a;
      double d1 = vec3.field_72448_b * f1 + vec3.field_72449_c * f2;
      double d2 = vec3.field_72449_c * f1 - vec3.field_72448_b * f2;
      return Vec3.func_72443_a(d0, d1, d2);
   }

   public static Vec3 rotateAroundY(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.field_72450_a * f1 + vec3.field_72449_c * f2;
      double d1 = vec3.field_72448_b;
      double d2 = vec3.field_72449_c * f1 - vec3.field_72450_a * f2;
      return Vec3.func_72443_a(d0, d1, d2);
   }

   public static Vec3 rotateAroundZ(Vec3 vec3, double angle) {
      double f1 = Math.cos(angle);
      double f2 = Math.sin(angle);
      double d0 = vec3.field_72450_a * f1 + vec3.field_72448_b * f2;
      double d1 = vec3.field_72448_b * f1 - vec3.field_72450_a * f2;
      double d2 = vec3.field_72449_c;
      return Vec3.func_72443_a(d0, d1, d2);
   }

   public static Vec3 centerOf(Entity entity) {
      return Vec3.func_72443_a(entity.field_70165_t, entity.field_70121_D.field_72338_b + entity.field_70131_O / 2.0F, entity.field_70161_v);
   }

   public static boolean equal(Vec3 vec3, Vec3 vec31) {
      if (vec3 == vec31) {
         return true;
      } else {
         return vec3 != null && vec31 != null
            ? vec3.field_72450_a == vec31.field_72450_a && vec3.field_72448_b == vec31.field_72448_b && vec3.field_72449_c == vec31.field_72449_c
            : false;
      }
   }

   public static Vec3 getPosition(Entity entity) {
      return Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u, entity.field_70161_v);
   }

   public static Vec3 getPosition(Entity entity, float partialTicks) {
      if (partialTicks == 1.0F) {
         return getPosition(entity);
      }

      double d0 = entity.field_70169_q + (entity.field_70165_t - entity.field_70169_q) * partialTicks;
      double d1 = entity.field_70167_r + (entity.field_70163_u - entity.field_70167_r) * partialTicks;
      double d2 = entity.field_70166_s + (entity.field_70161_v - entity.field_70166_s) * partialTicks;
      return Vec3.func_72443_a(d0, d1, d2);
   }

   public static double getOffset(EntityLivingBase entity) {
      if (entity instanceof EntitySpellDuplicate && ((EntitySpellDuplicate)entity).getOwner() instanceof EntityPlayer) {
         return 1.62F;
      }

      double yOffset = entity.func_70047_e();
      if (entity.field_70170_p.field_72995_K && entity instanceof EntityPlayer) {
         yOffset -= ((EntityPlayer)entity).getDefaultEyeHeight();
         if (!FiskHeroes.proxy.isClientPlayer(entity)) {
            yOffset += 1.62F;
         }
      }

      return yOffset;
   }

   public static Vec3 getSideCoordsRenderYawOffset(EntityLivingBase entity, double amount, boolean side) {
      return getSideCoordsRenderYawOffset(entity, amount, side ? -90 : 90);
   }

   public static Vec3 getSideCoordsRenderYawOffset(EntityLivingBase entity, double amount, int side) {
      float pitch = 0.0F;
      float yaw = entity.field_70761_aq + side;
      float f3 = MathHelper.func_76134_b(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = MathHelper.func_76126_a(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -MathHelper.func_76134_b(-pitch * (float) (Math.PI / 180.0));
      float yScale = MathHelper.func_76126_a(-pitch * (float) (Math.PI / 180.0));
      float xScale = f4 * f5;
      float zScale = f3 * f5;
      return Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u + getOffset(entity), entity.field_70161_v)
         .func_72441_c(xScale * amount, yScale * amount, zScale * amount);
   }

   public static Vec3 getFrontCoordsRenderYawOffset(EntityLivingBase entity, double amount, boolean applyPitch) {
      float pitch = applyPitch ? entity.field_70125_A : 0.0F;
      float yaw = entity.field_70761_aq;
      float f3 = MathHelper.func_76134_b(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = MathHelper.func_76126_a(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -MathHelper.func_76134_b(-pitch * (float) (Math.PI / 180.0));
      float yScale = MathHelper.func_76126_a(-pitch * (float) (Math.PI / 180.0));
      float xScale = f4 * f5;
      float zScale = f3 * f5;
      return Vec3.func_72443_a(entity.field_70165_t, entity.field_70163_u + getOffset(entity), entity.field_70161_v)
         .func_72441_c(xScale * amount, yScale * amount, zScale * amount);
   }

   public static <T extends Entity> List<T> getEntitiesNear(Class<T> type, World world, double x, double y, double z, double radius) {
      return world.func_72872_a(type, AxisAlignedBB.func_72330_a(x - radius, y - radius, z - radius, x + radius, y + radius, z + radius));
   }

   public static Vec3 create(float... array) {
      return Vec3.func_72443_a(array[0], array[1], array[2]);
   }

   public static Vec3 computeNormals(Vec3... v) {
      return v[1].func_72444_a(v[2]).func_72431_c(v[1].func_72444_a(v[0])).func_72432_b();
   }

   public static Point2d xz(Vec3 v) {
      return new Point2d(v.field_72450_a, v.field_72449_c);
   }

   public static Point2d yx(Vec3 v) {
      return new Point2d(v.field_72448_b, v.field_72450_a);
   }

   public static Point2d yz(Vec3 v) {
      return new Point2d(v.field_72448_b, v.field_72449_c);
   }

   public static Vec3 bez(Vec3 a, Vec3 b, Vec3 c, float t) {
      Point2d xz = bez(xz(a), xz(b), xz(c), t);
      Point2d yx = bez(yx(a), yx(b), yx(c), t);
      Point2d yz = bez(yz(a), yz(b), yz(c), t);
      return Vec3.func_72443_a(xz.x, (yx.x + yz.x) / 2.0, xz.y);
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
      float f = MathHelper.func_76133_a(p.x * p.x + p.y * p.y + p.z * p.z);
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
      return Vec3.func_72443_a(p.x, p.y, p.z);
   }

   public static AxisAlignedBB aabb(Vec3 a, Vec3 b) {
      AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(a.field_72450_a, a.field_72448_b, a.field_72449_c, a.field_72450_a, a.field_72448_b, a.field_72449_c);
      return aabb.func_72321_a(b.field_72450_a - a.field_72450_a, b.field_72448_b - a.field_72448_b, b.field_72449_c - a.field_72449_c);
   }

   public static Vec3 nearestPointOnLine(Vec3 start, Vec3 end, Vec3 p) {
      Vec3 line = start.func_72444_a(end);
      double length = line.func_72433_c();
      line = line.func_72432_b();
      return add(start, multiply(line, MathHelper.func_151237_a(start.func_72444_a(p).func_72430_b(line), 0.0, length)));
   }
}
