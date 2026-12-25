package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.Vectors;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.Level;

/**
 * Port fiel de Projectile (1.7.10): base de projéteis simulados — simulate/execute/interceptação
 * originais integrais. Barreiras FiskTag (ShieldBarrier/FiskTagSession) são hooks da fase 5.
 */
public abstract class Projectile {
   public final short id;
   public final ProjectileRay ray;

   public Projectile(short id, ProjectileRay ray) {
      this.id = id;
      this.ray = ray;
   }

   public void handleBlockCollision(Level world, ProjectileTarget target, Vec3 direction) {
   }

   public boolean handleEntityCollision(Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return !this.ray.isPiercing();
   }

   public boolean handleOtherCollision(Level world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return !this.ray.isPiercing() || obj instanceof CollisionObject && !((CollisionObject)obj).canPierce(this);
   }

   public Projectile.Result simulate(Level world, long time) {
      this.ray.prevProgress = this.ray.progress++;
      if (this.ray.maxProgress != null) {
         if (this.ray.progress > this.ray.maxProgress + this.ray.getTrailLength() + 1.0) {
            return Projectile.Result.DISCARD;
         }
      } else {
         Vec3 pos0 = this.ray.getOffsetPosition(-1.0);
         Vec3 pos1 = this.ray.getOffsetPosition(0.0);
         List<HitResult> list = this.computeEntityIntercepts(world, pos0, pos1);
         if (!list.isEmpty()) {
            double speed = this.ray.getOrigin().distanceTo(this.ray.getTarget().toVec3()) / this.ray.getDuration();

            for (HitResult hit : list) {
               Vec3 hitVec = hit.getLocation();
               Entity entity = hit instanceof EntityHitResult ? ((EntityHitResult)hit).getEntity() : null;
               if (entity != null
                  ? this.handleEntityCollision(entity, hitVec, pos1.subtract(pos0).normalize(), 0)
                  : this.handleOtherCollision(world, hit, hitVec, pos1.subtract(pos0).normalize(), 0)) {
                  double d = pos0.distanceTo(hitVec);
                  this.ray.progress -= 1.0 - (d + 0.4) / speed;
                  this.ray.maxProgress = this.ray.progress;
                  if (this.ray.getTrailLength() == 0) {
                     return Projectile.Result.DISCARD;
                  }

                  return Projectile.Result.CONTINUE;
               }
            }
         }

         if (this.ray.progress > this.ray.getDuration()) {
            if (this.ray.getTarget().isBlock()) {
               this.handleBlockCollision(world, this.ray.getTarget(), this.ray.getTarget().subtract(pos0).normalize());
            }

            this.ray.maxProgress = this.ray.getDuration();
            return this.ray.getTrailLength() == 0 ? Projectile.Result.DISCARD : Projectile.Result.CONTINUE;
         }
      }

      return Projectile.Result.CONTINUE;
   }

   public void execute(Level world) {
      Vec3 origin = this.ray.getOrigin();
      ProjectileTarget target = this.ray.getTarget();
      if (this.ray.getTarget().isBlock()) {
         this.handleBlockCollision(world, target, target.subtract(origin).normalize());
      }
   }

   // fiel: interceptações ordenadas por distância — barreiras fisktag na fase 5
   private List<HitResult> computeEntityIntercepts(Level world, Vec3 origin, Vec3 target) {
      if (!this.ray.isPiercing()) {
         HitResult mop = this.computeEntityIntercept(world, origin, target);
         return mop != null ? Collections.singletonList(mop) : Collections.emptyList();
      }

      float r = (float)this.ray.getRadius();
      AABB bounds = Vectors.aabb(origin, target).inflate(r, r, r);
      List<Entity> entities = world.getEntities(this.ray.getShooter(), bounds);
      Map<HitResult, Double> map = new HashMap<>();
      // fiel: barreiras de escudo fisktag (ShieldBarrier/FiskTagSession) — fase 5
      double maxDist = Double.MAX_VALUE;

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.getBbHeight() + r;
            AABB aabb = entity.getBoundingBox().inflate(border, border, border);
            java.util.Optional<Vec3> clip = aabb.clip(origin, target);
            if (clip.isPresent()) {
               HitResult mop = new net.minecraft.world.phys.BlockHitResult(clip.get(), net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.containing(clip.get()), false);
               double d = origin.distanceTo(mop.getLocation());
               if (!(d >= maxDist)) {
                  map.put(mop, d);
               }
            } else if (aabb.contains(origin)) {
               map.put(new EntityHitResult(entity, origin), 0.0);
            }
         }
      }

      return map.entrySet().stream().sorted(Comparator.comparing(Entry::getValue)).map(Entry::getKey).collect(Collectors.toList());
   }

   private HitResult computeEntityIntercept(Level world, Vec3 origin, Vec3 target) {
      float r = (float)this.ray.getRadius();
      AABB bounds = Vectors.aabb(origin, target).inflate(r, r, r);
      List<Entity> entities = world.getEntities(this.ray.getShooter(), bounds);
      HitResult rayTrace = null;
      double minDist = Double.MAX_VALUE;

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.getBbHeight() + r;
            AABB aabb = entity.getBoundingBox().inflate(border, border, border);
            java.util.Optional<Vec3> clip = aabb.clip(origin, target);
            if (clip.isEmpty()) {
               if (aabb.contains(origin)) {
                  return new EntityHitResult(entity, origin);
               }
            } else {
               HitResult mop = new net.minecraft.world.phys.BlockHitResult(clip.get(), net.minecraft.core.Direction.UP, net.minecraft.core.BlockPos.containing(clip.get()), false);
               double d = origin.distanceTo(mop.getLocation());
               if (d < minDist) {
                  rayTrace = mop;
                  minDist = d;
               }
            }
         }
      }

      // fiel: barreiras de escudo fisktag — fase 5
      return rayTrace;
   }

   private boolean canCollideWith(Entity entity) {
      return entity.canBeCollidedWith() && entity.isAlive() && !SHPredicates.ABSOLUTE_INTANGIBILITY.and(SHPredicates.IS_INTANGIBLE).test(entity);
   }

   public enum Result {
      CONTINUE,
      DISCARD;

      Result() {
      }
   }
}
