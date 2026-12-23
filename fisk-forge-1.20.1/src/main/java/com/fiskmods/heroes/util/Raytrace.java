package com.fiskmods.heroes.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel do Raytrace (1.7.10) para 1.20.1 — mesma logica de selecao de
 * entidades e blocos. MovingObjectPosition foi recriada fielmente.
 */
public interface Raytrace {
   int LIQUIDS = 1;
   int NO_BB = 2;
   int UNKNOWN = 4;

   /**
    * Equivalente ao World.rayTraceBlocks(src, dst, stopOnLiquid,
    * ignoreBlockWithoutBoundingBox, returnLastUncollidableBlock) do 1.7.10.
    */
   static MovingObjectPosition rayTraceBlocks_1710(Level world, Vec3 src, Vec3 dst, int flags) {
      boolean stopOnLiquid = (flags & LIQUIDS) != 0;
      boolean ignoreBlockWithoutBB = (flags & NO_BB) == 0;
      boolean returnLastUncollidable = (flags & UNKNOWN) != 0;
      ClipContext.Block blockMode = ignoreBlockWithoutBB ? ClipContext.Block.OUTLINE : ClipContext.Block.COLLIDER;
      ClipContext.Fluid fluidMode = stopOnLiquid ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE;
      HitResult hit = world.clip(new ClipContext(src, dst, blockMode, fluidMode, null));
      MovingObjectPosition mop = MovingObjectPosition.fromHitResult(hit);
      if (mop != null && mop.typeOfHit() == MovingObjectPosition.MovingObjectType.MISS && returnLastUncollidable) {
         // 1.7.10 retornava a posicao do ultimo bloco nao-colidivel (tipo MISS)
         return MovingObjectPosition.miss(dst, Direction.getNearest(dst.x - src.x, dst.y - src.y, dst.z - src.z), new BlockPos((int)Math.floor(dst.x), (int)Math.floor(dst.y), (int)Math.floor(dst.z)));
      }

      return mop;
   }

   static MovingObjectPosition rayTrace(LivingEntity entity, double range, int flags, float partialTicks) {
      return rayTrace(entity, range, 0.0F, flags, partialTicks);
   }

   static MovingObjectPosition rayTrace(Entity e, Vec3 src, Vec3 dir, float borderSize, int flags) {
      Vec3 dst = Vectors.add(src, dir);
      MovingObjectPosition mop = rayTraceBlocks_1710(e.level(), Vectors.copy(src), Vectors.copy(dst), flags);
      if (mop != null) {
         dst = Vectors.copy(mop.hitVec);
      }

      List<Entity> list = e.level()
         .getEntities(e, e.getBoundingBox().expandTowards(e.getDeltaMovement()).inflate(1.0, 1.0, 1.0));
      Entity target = null;
      double newLength = 0.0;

      for (Entity entity : list) {
         if (entity.canBeCollidedWith()) {
            AABB aabb = entity.getBoundingBox().inflate(borderSize, borderSize, borderSize);
            Optional<Vec3> clip = aabb.clip(src, dst);
            if (clip.isPresent()) {
               double dist = src.distanceTo(clip.get());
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

   static MovingObjectPosition rayTrace(LivingEntity entity, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).add(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
      MovingObjectPosition rayTrace = rayTraceBlocks_1710(entity.level(), Vectors.copy(src), Vectors.copy(dest), flags);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.hitVec.distanceTo(src) : range;
      double newLength = length;

      for (Entity target : entity.level()
         .getEntities(
            entity,
            entity.getBoundingBox().expandTowards(look.x * range, look.y * range, look.z * range).inflate(1.0, 1.0, 1.0)
         )) {
         if (target.canBeCollidedWith()) {
            float border = target.getPickRadius() + borderSize;
            AABB aabb = target.getBoundingBox().inflate(border, border, border);
            Optional<Vec3> clip = aabb.clip(src, dest);
            Vec3 mop = clip.orElse(null);
            if (aabb.contains(src)) {
               if (0.0 < newLength || newLength == 0.0) {
                  pointedEntity = target;
                  hitVec = mop == null ? src : mop;
                  newLength = 0.0;
               }
            } else if (mop != null) {
               double distance = src.distanceTo(mop);
               if (distance < newLength || newLength == 0.0) {
                  // 1.7.10: proprio veiculo nao era alvo (canRiderInteract padrao false)
                  if (target != entity.getVehicle() || canRiderInteract(target)) {
                     pointedEntity = target;
                     hitVec = mop;
                     newLength = distance;
                  } else if (newLength == 0.0) {
                     pointedEntity = target;
                     hitVec = mop;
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

   static MovingObjectPosition rayTraceAll(LivingEntity entity, List<Entity> targets, double range, float borderSize, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).add(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
      MovingObjectPosition rayTrace = rayTraceBlocks_1710(entity.level(), Vectors.copy(src), Vectors.copy(dest), flags);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? rayTrace.hitVec.distanceTo(src) : range;
      double newLength = length;

      for (Entity target : entity.level()
         .getEntities(
            entity,
            entity.getBoundingBox().expandTowards(look.x * range, look.y * range, look.z * range).inflate(1.0, 1.0, 1.0)
         )) {
         if (target.canBeCollidedWith()) {
            float border = target.getPickRadius() + borderSize;
            AABB aabb = target.getBoundingBox().inflate(border, border, border);
            Optional<Vec3> clip = aabb.clip(src, dest);
            Vec3 mop = clip.orElse(null);
            if (aabb.contains(src)) {
               if (Math.max(target.getBbWidth(), target.getBbHeight()) >= borderSize) {
                  if (newLength >= 0.0) {
                     pointedEntity = target;
                     hitVec = mop == null ? src : mop;
                     newLength = 0.0;
                  }
               } else {
                  targets.add(target);
               }
            } else if (mop != null) {
               if (Math.max(target.getBbWidth(), target.getBbHeight()) >= borderSize) {
                  double distance = src.distanceTo(mop);
                  if (distance < newLength || newLength == 0.0) {
                     if (target != entity.getVehicle() || canRiderInteract(target)) {
                        pointedEntity = target;
                        hitVec = mop;
                        newLength = distance;
                     } else if (newLength == 0.0) {
                        pointedEntity = target;
                        hitVec = mop;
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
         if (rayTrace.entityHit != null) {
            targets.add(rayTrace.entityHit);
         }
      }

      return rayTrace;
   }

   static MovingObjectPosition rayTrace(LivingEntity entity, List<Entity> targets, float radius, double range) {
      if (radius > 0.0F) {
         return rayTraceAll(entity, targets, range, radius, 4, 1.0F);
      }

      MovingObjectPosition mop = rayTrace(entity, range, 4, 1.0F);
      if (mop != null && mop.entityHit != null) {
         targets.add(mop.entityHit);
      }

      return mop;
   }

   static MovingObjectPosition rayTraceBlocks(Level world, Vec3 src, Vec3 dst, int flags) {
      MovingObjectPosition rayTrace = rayTraceBlocks_1710(world, Vectors.copy(src), Vectors.copy(dst), flags);
      if (rayTrace != null) {
         rayTrace.hitInfo = rayTrace.hitVec.distanceTo(src);
      }

      return rayTrace;
   }

   static MovingObjectPosition rayTraceBlocks(LivingEntity entity, double range, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).add(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dst = Vectors.add(src, Vectors.multiply(look, range));
      return rayTraceBlocks(entity.level(), src, dst, flags);
   }

   /**
    * 1.7.10: Forge adicionava Entity.canRiderInteract() (padrao false).
    * PORT-PENDENTE(fase 5): overrides por entidade (ex.: carrinhos) quando as
    * entidades do mod forem portadas.
    */
   static boolean canRiderInteract(Entity entity) {
      return false;
   }
}
