package com.fiskmods.heroes.util;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface Raytrace {
   int LIQUIDS = 1;
   int NO_BB = 2;
   int UNKNOWN = 4;

   static MovingObjectPosition rayTrace(EntityLivingBase entity, double range, int flags, float partialTicks) {
      return rayTrace(entity, range, 0.0F, flags, partialTicks);
   }

   static MovingObjectPosition rayTrace(Entity e, Vec3 src, Vec3 dir, float borderSize, int flags) {
      Vec3 dst = Vectors.add(src, dir);
      MovingObjectPosition mop = e.field_70170_p.func_147447_a(Vectors.copy(src), Vectors.copy(dst), (flags & 1) != 0, (flags & 2) == 0, (flags & 4) != 0);
      if (mop != null) {
         dst = Vectors.copy(mop.field_72307_f);
      }

      List<Entity> list = e.field_70170_p
         .func_72839_b(e, e.field_70121_D.func_72321_a(e.field_70159_w, e.field_70181_x, e.field_70179_y).func_72314_b(1.0, 1.0, 1.0));
      Entity target = null;
      double newLength = 0.0;

      for (Entity entity : list) {
         if (entity.func_70067_L()) {
            AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(borderSize, borderSize, borderSize);
            MovingObjectPosition mop1 = aabb.func_72327_a(src, dst);
            if (mop1 != null) {
               double dist = src.func_72438_d(mop1.field_72307_f);
               if (dist < newLength || newLength == 0.0) {
                  target = entity;
                  newLength = dist;
               }
            }
         }
      }

      if (target != null) {
         mop = new MovingObjectPosition(target);
      }

      return mop;
   }

   static MovingObjectPosition rayTrace(EntityLivingBase entity, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.func_70676_i(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).func_72441_c(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
      MovingObjectPosition rayTrace = entity.field_70170_p
         .func_147447_a(Vectors.copy(src), Vectors.copy(dest), (flags & 1) != 0, (flags & 2) == 0, (flags & 4) != 0);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.field_72307_f.func_72438_d(src) : range;
      double newLength = length;

      for (Entity target : entity.field_70170_p
         .func_72839_b(
            entity,
            entity.field_70121_D.func_72321_a(look.field_72450_a * range, look.field_72448_b * range, look.field_72449_c * range).func_72314_b(1.0, 1.0, 1.0)
         )) {
         if (target.func_70067_L()) {
            float border = target.func_70111_Y() + borderSize;
            AxisAlignedBB aabb = target.field_70121_D.func_72314_b(border, border, border);
            MovingObjectPosition mop = aabb.func_72327_a(src, dest);
            if (aabb.func_72318_a(src)) {
               if (0.0 < newLength || newLength == 0.0) {
                  pointedEntity = target;
                  hitVec = mop == null ? src : mop.field_72307_f;
                  newLength = 0.0;
               }
            } else if (mop != null) {
               double distance = src.func_72438_d(mop.field_72307_f);
               if (distance < newLength || newLength == 0.0) {
                  if (target != entity.field_70154_o || target.canRiderInteract()) {
                     pointedEntity = target;
                     hitVec = mop.field_72307_f;
                     newLength = distance;
                  } else if (newLength == 0.0) {
                     pointedEntity = target;
                     hitVec = mop.field_72307_f;
                  }
               }
            }
         }
      }

      if (pointedEntity != null && (newLength < length || rayTrace == null)) {
         rayTrace = new MovingObjectPosition(pointedEntity, hitVec);
      }

      if (rayTrace != null) {
         rayTrace.hitInfo = newLength;
      }

      return rayTrace;
   }

   static MovingObjectPosition rayTraceAll(EntityLivingBase entity, List<Entity> targets, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.func_70676_i(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).func_72441_c(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
      MovingObjectPosition rayTrace = entity.field_70170_p
         .func_147447_a(Vectors.copy(src), Vectors.copy(dest), (flags & 1) != 0, (flags & 2) == 0, (flags & 4) != 0);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.field_72307_f.func_72438_d(src) : range;
      double newLength = length;

      for (Entity target : entity.field_70170_p
         .func_72839_b(
            entity,
            entity.field_70121_D.func_72321_a(look.field_72450_a * range, look.field_72448_b * range, look.field_72449_c * range).func_72314_b(1.0, 1.0, 1.0)
         )) {
         if (target.func_70067_L()) {
            float border = target.func_70111_Y() + borderSize;
            AxisAlignedBB aabb = target.field_70121_D.func_72314_b(border, border, border);
            MovingObjectPosition mop = aabb.func_72327_a(src, dest);
            if (aabb.func_72318_a(src)) {
               if (Math.max(target.field_70130_N, target.field_70131_O) >= borderSize) {
                  if (newLength >= 0.0) {
                     pointedEntity = target;
                     hitVec = mop == null ? src : mop.field_72307_f;
                     newLength = 0.0;
                  }
               } else {
                  targets.add(target);
               }
            } else if (mop != null) {
               if (Math.max(target.field_70130_N, target.field_70131_O) >= borderSize) {
                  double distance = src.func_72438_d(mop.field_72307_f);
                  if (distance < newLength || newLength == 0.0) {
                     if (target != entity.field_70154_o || target.canRiderInteract()) {
                        pointedEntity = target;
                        hitVec = mop.field_72307_f;
                        newLength = distance;
                     } else if (newLength == 0.0) {
                        pointedEntity = target;
                        hitVec = mop.field_72307_f;
                     }
                  }
               } else {
                  targets.add(target);
               }
            }
         }
      }

      if (pointedEntity != null && (newLength < length || rayTrace == null)) {
         rayTrace = new MovingObjectPosition(pointedEntity, hitVec);
      }

      if (rayTrace != null) {
         rayTrace.hitInfo = newLength;
         if (rayTrace.field_72308_g != null) {
            targets.add(rayTrace.field_72308_g);
         }
      }

      return rayTrace;
   }

   static MovingObjectPosition rayTrace(EntityLivingBase entity, List<Entity> targets, float radius, double range) {
      if (radius > 0.0F) {
         return rayTraceAll(entity, targets, range, radius, 4, 1.0F);
      }

      MovingObjectPosition mop = rayTrace(entity, range, 4, 1.0F);
      if (mop != null && mop.field_72308_g != null) {
         targets.add(mop.field_72308_g);
      }

      return mop;
   }

   static MovingObjectPosition rayTraceBlocks(World world, Vec3 src, Vec3 dst, int flags) {
      MovingObjectPosition rayTrace = world.func_147447_a(Vectors.copy(src), Vectors.copy(dst), (flags & 1) != 0, (flags & 2) == 0, (flags & 4) != 0);
      if (rayTrace != null) {
         rayTrace.hitInfo = rayTrace.field_72307_f.func_72438_d(src);
      }

      return rayTrace;
   }

   static MovingObjectPosition rayTraceBlocks(EntityLivingBase entity, double range, int flags, float partialTicks) {
      Vec3 look = entity.func_70676_i(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).func_72441_c(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dst = Vectors.add(src, Vectors.multiply(look, range));
      return rayTraceBlocks(entity.field_70170_p, src, dst, flags);
   }
}
