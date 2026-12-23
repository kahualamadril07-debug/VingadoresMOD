package com.fiskmods.heroes.common.projectile;

import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.Vectors;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
         List<MovingObjectPosition> list = this.computeEntityIntercepts(world, pos0, pos1);
         if (!list.isEmpty()) {
            double speed = this.ray.getOrigin().distanceTo(this.ray.getTarget()) / this.ray.getDuration();

            for (MovingObjectPosition mop : list) {
               if (mop.entityHit != null
                  ? this.handleEntityCollision(mop.entityHit, mop.hitVec, pos1.subtract(pos0).normalize(), mop.sideHit)
                  : this.handleOtherCollision(world, mop.hitInfo, mop.hitVec, pos1.subtract(pos0).normalize(), mop.sideHit)) {
                  double d = pos0.distanceTo(mop.hitVec);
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

   private List<MovingObjectPosition> computeEntityIntercepts(Level world, Vec3 origin, Vec3 target) {
      if (!this.ray.isPiercing()) {
         MovingObjectPosition mop = this.computeEntityIntercept(world, origin, target);
         return mop != null ? Collections.singletonList(mop) : Collections.emptyList();
      }

      float r = (float)this.ray.getRadius();
      AABB bounds = Vectors.aabb(origin, target).expand(r, r, r);
      List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(this.ray.getShooter(), bounds);
      Map<MovingObjectPosition, Double> map = new HashMap<>();
      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      double maxDist = Double.MAX_VALUE;
      if (match != null) {
         for (ShieldBarrier barrier : match.shields) {
            AABB aabb = barrier.getBounds().expand(r, r, r);
            MovingObjectPosition mop = aabb.calculateIntercept(origin, target);
            if (mop != null) {
               double d = origin.squareDistanceTo(mop.hitVec);
               if (d < maxDist) {
                  maxDist = origin.squareDistanceTo(mop.hitVec);
               }
            } else if (aabb.isVecInside(origin)) {
               mop = new MovingObjectPosition(null, origin);
               mop.hitInfo = barrier;
               return Collections.singletonList(mop);
            }
         }
      }

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.getCollisionBorderSize() + r;
            AABB aabb = entity.boundingBox.expand(border, border, border);
            MovingObjectPosition mop = aabb.calculateIntercept(origin, target);
            if (mop != null) {
               double d = origin.squareDistanceTo(mop.hitVec);
               if (!(d >= maxDist)) {
                  mop.entityHit = entity;
                  map.put(mop, d);
               }
            } else if (aabb.isVecInside(origin)) {
               map.put(new MovingObjectPosition(entity, origin), 0.0);
            }
         }
      }

      return map.entrySet().stream().sorted(Comparator.comparing(Entry::getValue)).map(Entry::getKey).collect(Collectors.toList());
   }

   private MovingObjectPosition computeEntityIntercept(Level world, Vec3 origin, Vec3 target) {
      float r = (float)this.ray.getRadius();
      AABB bounds = Vectors.aabb(origin, target).expand(r, r, r);
      List<Entity> entities = world.getEntitiesWithinAABBExcludingEntity(this.ray.getShooter(), bounds);
      MovingObjectPosition rayTrace = null;
      double minDist = Double.MAX_VALUE;

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.getCollisionBorderSize() + r;
            AABB aabb = entity.boundingBox.expand(border, border, border);
            MovingObjectPosition mop = aabb.calculateIntercept(origin, target);
            if (mop == null) {
               if (aabb.isVecInside(origin)) {
                  return new MovingObjectPosition(entity, origin);
               }
            } else {
               double d = origin.squareDistanceTo(mop.hitVec);
               if (d < minDist) {
                  rayTrace = mop;
                  minDist = d;
                  mop.entityHit = entity;
               }
            }
         }
      }

      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         for (ShieldBarrier barrier : match.shields) {
            AABB aabb = barrier.getBounds().expand(r, r, r);
            MovingObjectPosition mop = aabb.calculateIntercept(origin, target);
            if (mop == null) {
               if (aabb.isVecInside(origin)) {
                  mop = new MovingObjectPosition(null, origin);
                  mop.hitInfo = barrier;
                  return mop;
               }
            } else {
               double d = origin.squareDistanceTo(mop.hitVec);
               if (d < minDist) {
                  rayTrace = mop;
                  minDist = d;
                  mop.hitInfo = barrier;
               }
            }
         }
      }

      return rayTrace;
   }

   private boolean canCollideWith(Entity entity) {
      return entity.canBeCollidedWith() && entity.isEntityAlive() && !SHPredicates.ABSOLUTE_INTANGIBILITY.and(SHPredicates.IS_INTANGIBLE).test(entity);
   }

   public enum Result {
      CONTINUE,
      DISCARD;

      Result() {
      }
   }
}
