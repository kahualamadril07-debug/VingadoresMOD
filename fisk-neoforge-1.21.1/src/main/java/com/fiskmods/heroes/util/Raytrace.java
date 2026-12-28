package com.fiskmods.heroes.util;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

// fiel: Raytrace original (1.7.10) integral — interface de utilitários de raytrace (blocos + entidades com
// borda de mira, nearest-hit e coleta de alvos), aqui classe com as assinaturas adjudicadas do stub.
// NOTA (1.21.1): contrato de miss restaurado do original — null sem hit (o clip moderno devolve MISS, convertido
// p/ null; todos os chamadores do port já tratam null/instanceof). O campo hitInfo (distância) do
// MovingObjectPosition original não tem lar no HitResult — chamadores recomputam via distância src->location.
// O flag UNKNOWN (latent blocks de 1.7) e o NO_BB (blocos sem bounding box) não têm equivalente exato:
// NO_BB vira OUTLINE, o padrão COLLIDER (≈ sem bounding box = sem hit). EntityHitResult exige location não-nula
// (o MOP(Entity) original a deixava null na variante src/dir).
public class Raytrace {
   public static final int LIQUIDS = 1;
   public static final int NO_BB = 2;
   public static final int UNKNOWN = 4;

   public Raytrace() {
   }

   // fiel: rayTrace(entity, range, flags, partialTicks) original — delegava à versão com borderSize 0
   public static HitResult rayTrace(Entity entity, float range, int flags, float partialTicks) {
      return rayTraceInternal(entity, null, range, 0.0F, flags, partialTicks, false);
   }

   // fiel: rayTrace(entity, range, borderSize, flags, partialTicks) original (3º parâmetro é a borda de mira)
   public static HitResult rayTrace(Entity entity, float range, float borderSize, int flags, float partialTicks) {
      return rayTraceInternal(entity, null, range, borderSize, flags, partialTicks, false);
   }

   // fiel: rayTrace(entity, src, dir, borderSize, flags) original — dir é deslocamento (não normalizado);
   // a caixa de busca é deslocada pela velocidade da entidade; borda sem pickRadius
   public static HitResult rayTrace(Entity e, Vec3 src, Vec3 dir, float borderSize, int flags) {
      Vec3 dst = Vectors.add(src, dir);
      HitResult mop = rayTraceBlocks(e.level(), Vectors.copy(src), Vectors.copy(dst), flags);
      if (mop != null) {
         dst = mop.getLocation();
      }

      double newLength = 0.0;
      Entity target = null;
      Vec3 hitVec = null;
      for (Entity entity : e.level().getEntities(e, e.getBoundingBox().move(e.getDeltaMovement()).inflate(1.0))) {
         if (entity.isAlive()) {
            AABB aabb = entity.getBoundingBox().inflate(borderSize);
            Optional<Vec3> mop1 = aabb.clip(src, dst);
            if (mop1.isPresent()) {
               double dist = src.distanceTo(mop1.get());
               if (dist < newLength || newLength == 0.0) {
                  target = entity;
                  hitVec = mop1.get();
                  newLength = dist;
               }
            }
         }
      }

      if (target != null) {
         mop = new EntityHitResult(target, hitVec);
      }

      return mop;
   }

   // fiel: rayTrace(entity, targets, radius, range) original — raio > 0 coleta utilizando rayTraceAll
   // (entidades pequenas entram na lista), senão o hit único é adicionado à lista
   public static HitResult rayTrace(Entity entity, List<Entity> targets, float radius, double range) {
      if (radius > 0.0F) {
         return rayTraceInternal(entity, targets, range, radius, 4, 1.0F, true);
      }

      return rayTraceInternal(entity, targets, range, 0.0F, 4, 1.0F, false);
   }

   // fiel: núcleo comum de rayTrace (borderSize) e rayTraceAll originais — clip de blocos primeiro (teto de
   // distância), depois o alvo de entidade mais próximo (com o portão max(bbWidth, bbHeight) >= borderSize e
   // a coleta p/ a lista no modo All)
   private static HitResult rayTraceInternal(Entity entity, List<Entity> targets, double range, float borderSize, int flags, float partialTicks, boolean collectAll) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).add(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dest = src.add(look.scale(range));
      HitResult rayTrace = rayTraceBlocks(entity.level(), src, dest, flags);
      Entity pointedEntity = null;
      Vec3 hitVec = null;
      double length = rayTrace != null ? src.distanceTo(rayTrace.getLocation()) : range;
      double newLength = length;

      for (Entity target : entity.level().getEntities(entity,
         entity.getBoundingBox().move(look.x * range, look.y * range, look.z * range).inflate(1.0))) {
         if (target.isAlive()) {
            float border = target.getPickRadius() + borderSize;
            AABB aabb = target.getBoundingBox().inflate(border);
            Optional<Vec3> mop = aabb.clip(src, dest);
            if (aabb.contains(src)) {
               if (collectAll) {
                  if (Math.max(target.getBbWidth(), target.getBbHeight()) >= borderSize) {
                     if (newLength >= 0.0) {
                        pointedEntity = target;
                        hitVec = mop.isPresent() ? mop.get() : src;
                        newLength = 0.0;
                     }
                  } else {
                     targets.add(target);
                  }
               } else if (0.0 < newLength || newLength == 0.0) {
                  pointedEntity = target;
                  hitVec = mop.isPresent() ? mop.get() : src;
                  newLength = 0.0;
               }
            } else if (mop.isPresent()) {
               if (collectAll && Math.max(target.getBbWidth(), target.getBbHeight()) < borderSize) {
                  targets.add(target);
               } else {
                  double distance = src.distanceTo(mop.get());
                  if (distance < newLength || newLength == 0.0) {
                     if (target != entity.getVehicle() || target.canRiderInteract()) {
                        pointedEntity = target;
                        hitVec = mop.get();
                        newLength = distance;
                     } else if (newLength == 0.0) {
                        pointedEntity = target;
                        hitVec = mop.get();
                     }
                  }
               }
            }
         }
      }

      if (pointedEntity != null && (newLength < length || rayTrace == null)) {
         rayTrace = new EntityHitResult(pointedEntity, hitVec);
      }

      if (rayTrace instanceof EntityHitResult ehr && targets != null) {
         targets.add(ehr.getEntity());
      }

      return rayTrace;
   }

   // fiel: rayTraceBlocks(entity, range, flags, partialTicks) original — olho interpolado + getOffset, delega
   public static HitResult rayTraceBlocks(Entity entity, double range, int flags, float partialTicks) {
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 src = Vectors.getPosition(entity, partialTicks).add(0.0, Vectors.getOffset(entity), 0.0);
      Vec3 dst = src.add(look.scale(range));
      return rayTraceBlocks(entity.level(), src, dst, flags);
   }

   // fiel: rayTraceBlocks(world, src, dst, flags) original — clip com os flags de líquido/NO_BB; null sem hit
   public static HitResult rayTraceBlocks(Level world, Vec3 src, Vec3 dst, int flags) {
      HitResult result = world.clip(new ClipContext(src, dst,
         (flags & NO_BB) != 0 ? ClipContext.Block.OUTLINE : ClipContext.Block.COLLIDER,
         (flags & LIQUIDS) != 0 ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE,
         CollisionContext.empty()));
      return result.getType() == HitResult.Type.MISS ? null : result;
   }

   // fiel: sobrecarga sem flags do original
   public static HitResult rayTraceBlocks(Level world, Vec3 src, Vec3 dst) {
      return rayTraceBlocks(world, src, dst, 0);
   }
}
