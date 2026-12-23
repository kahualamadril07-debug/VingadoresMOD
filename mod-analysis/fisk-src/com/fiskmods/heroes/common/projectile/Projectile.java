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
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class Projectile {
   public final short id;
   public final ProjectileRay ray;

   public Projectile(short id, ProjectileRay ray) {
      this.id = id;
      this.ray = ray;
   }

   public void handleBlockCollision(World world, ProjectileTarget target, Vec3 direction) {
   }

   public boolean handleEntityCollision(Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return !this.ray.isPiercing();
   }

   public boolean handleOtherCollision(World world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return !this.ray.isPiercing() || obj instanceof CollisionObject && !((CollisionObject)obj).canPierce(this);
   }

   public Projectile.Result simulate(World world, long time) {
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
            double speed = this.ray.getOrigin().func_72438_d(this.ray.getTarget()) / this.ray.getDuration();

            for (MovingObjectPosition mop : list) {
               if (mop.field_72308_g != null
                  ? this.handleEntityCollision(mop.field_72308_g, mop.field_72307_f, pos1.func_72444_a(pos0).func_72432_b(), mop.field_72310_e)
                  : this.handleOtherCollision(world, mop.hitInfo, mop.field_72307_f, pos1.func_72444_a(pos0).func_72432_b(), mop.field_72310_e)) {
                  double d = pos0.func_72438_d(mop.field_72307_f);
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
               this.handleBlockCollision(world, this.ray.getTarget(), this.ray.getTarget().func_72444_a(pos0).func_72432_b());
            }

            this.ray.maxProgress = this.ray.getDuration();
            return this.ray.getTrailLength() == 0 ? Projectile.Result.DISCARD : Projectile.Result.CONTINUE;
         }
      }

      return Projectile.Result.CONTINUE;
   }

   public void execute(World world) {
      Vec3 origin = this.ray.getOrigin();
      ProjectileTarget target = this.ray.getTarget();
      if (this.ray.getTarget().isBlock()) {
         this.handleBlockCollision(world, target, target.func_72444_a(origin).func_72432_b());
      }
   }

   private List<MovingObjectPosition> computeEntityIntercepts(World world, Vec3 origin, Vec3 target) {
      if (!this.ray.isPiercing()) {
         MovingObjectPosition mop = this.computeEntityIntercept(world, origin, target);
         return mop != null ? Collections.singletonList(mop) : Collections.emptyList();
      }

      float r = (float)this.ray.getRadius();
      AxisAlignedBB bounds = Vectors.aabb(origin, target).func_72314_b(r, r, r);
      List<Entity> entities = world.func_72839_b(this.ray.getShooter(), bounds);
      Map<MovingObjectPosition, Double> map = new HashMap<>();
      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      double maxDist = Double.MAX_VALUE;
      if (match != null) {
         for (ShieldBarrier barrier : match.shields) {
            AxisAlignedBB aabb = barrier.getBounds().func_72314_b(r, r, r);
            MovingObjectPosition mop = aabb.func_72327_a(origin, target);
            if (mop != null) {
               double d = origin.func_72436_e(mop.field_72307_f);
               if (d < maxDist) {
                  maxDist = origin.func_72436_e(mop.field_72307_f);
               }
            } else if (aabb.func_72318_a(origin)) {
               mop = new MovingObjectPosition(null, origin);
               mop.hitInfo = barrier;
               return Collections.singletonList(mop);
            }
         }
      }

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.func_70111_Y() + r;
            AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(border, border, border);
            MovingObjectPosition mop = aabb.func_72327_a(origin, target);
            if (mop != null) {
               double d = origin.func_72436_e(mop.field_72307_f);
               if (!(d >= maxDist)) {
                  mop.field_72308_g = entity;
                  map.put(mop, d);
               }
            } else if (aabb.func_72318_a(origin)) {
               map.put(new MovingObjectPosition(entity, origin), 0.0);
            }
         }
      }

      return map.entrySet().stream().sorted(Comparator.comparing(Entry::getValue)).map(Entry::getKey).collect(Collectors.toList());
   }

   private MovingObjectPosition computeEntityIntercept(World world, Vec3 origin, Vec3 target) {
      float r = (float)this.ray.getRadius();
      AxisAlignedBB bounds = Vectors.aabb(origin, target).func_72314_b(r, r, r);
      List<Entity> entities = world.func_72839_b(this.ray.getShooter(), bounds);
      MovingObjectPosition rayTrace = null;
      double minDist = Double.MAX_VALUE;

      for (Entity entity : entities) {
         if (this.canCollideWith(entity)) {
            float border = entity.func_70111_Y() + r;
            AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(border, border, border);
            MovingObjectPosition mop = aabb.func_72327_a(origin, target);
            if (mop == null) {
               if (aabb.func_72318_a(origin)) {
                  return new MovingObjectPosition(entity, origin);
               }
            } else {
               double d = origin.func_72436_e(mop.field_72307_f);
               if (d < minDist) {
                  rayTrace = mop;
                  minDist = d;
                  mop.field_72308_g = entity;
               }
            }
         }
      }

      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         for (ShieldBarrier barrier : match.shields) {
            AxisAlignedBB aabb = barrier.getBounds().func_72314_b(r, r, r);
            MovingObjectPosition mop = aabb.func_72327_a(origin, target);
            if (mop == null) {
               if (aabb.func_72318_a(origin)) {
                  mop = new MovingObjectPosition(null, origin);
                  mop.hitInfo = barrier;
                  return mop;
               }
            } else {
               double d = origin.func_72436_e(mop.field_72307_f);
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
      return entity.func_70067_L() && entity.func_70089_S() && !SHPredicates.ABSOLUTE_INTANGIBILITY.and(SHPredicates.IS_INTANGIBLE).test(entity);
   }

   public enum Result {
      CONTINUE,
      DISCARD;

      Result() {
      }
   }
}
