package com.fiskmods.fisktag.common.weapon.projectile.impact;

import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ImpactArc (1.7.10): AxisAlignedBB vira AABB; func_142014_c vira canHarmPlayer (jogador). */
public class ImpactArc extends ImpactNormal {
   private float range = 2.0F;
   private Float rangeOnHit;
   private float speed = 4.0F;
   private float hitRadius = 0.1F;
   private int trailLength = 4;
   private int maxArcs = 3;
   private boolean piercing;

   public ImpactArc() {
   }

   @Override
   public boolean handleEntityCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Entity entity,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      if (behavior.data == null) {
         behavior.data = new ImpactArc.ArcData(entity != null);
      }

      if (((ImpactArc.ArcData)behavior.data).tryHit(entity)) {
         this.handle(projectile, entity.level(), hitVec, direction, weapon, e, behavior, entity, null);
         return super.handleEntityCollision(projectile, weapon, e, behavior, entity, hitVec, direction, sideHit);
      } else {
         this.handle(projectile, entity.level(), hitVec, direction, weapon, e, behavior, entity, null);
         return false;
      }
   }

   @Override
   public void handleBlockCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Level world,
      ProjectileTarget target,
      Vec3 direction
   ) {
      super.handleBlockCollision(projectile, weapon, e, behavior, world, target, direction);
      this.handle(projectile, world, target.toVec3(), direction, weapon, e, behavior, null, target.sideHit);
   }

   private void handle(
      SimulatedProjectile projectile,
      Level world,
      Vec3 target,
      Vec3 direction,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      Entity entityHit,
      Integer sideHit
   ) {
      ImpactArc.ArcData data;
      if (!world.isClientSide && ((data = (ImpactArc.ArcData)behavior.data) == null || data.bounces <= this.maxArcs)) {
         if (data == null) {
            data = new ImpactArc.ArcData(entityHit != null);
         }

         LivingEntity shooter = null;
         Vec3 src = target;
         float r = data.firstShotHitEntity && this.rangeOnHit != null ? this.rangeOnHit : this.range;
         if (sideHit != null) {
            src = Vectors.copy(target);
            Direction side = Direction.from3DDataValue(sideHit);
            float f = 0.1F;
            src = new Vec3(src.x + side.getStepX() * f, src.y + side.getStepY() * f, src.z + side.getStepZ() * f);
         }

         if (projectile.ray.getShooter() instanceof LivingEntity living) {
            shooter = living;
         }

         AABB aabb = new AABB(target.x, target.y, target.z, target.x, target.y, target.z);
         List<LivingEntity> list = world.getEntitiesOfClass(LivingEntity.class, aabb.inflate(r));
         LivingEntity closest = null;
         double d = -1.0;

         for (int i = 0; i < list.size(); i++) {
            LivingEntity entity = list.get(i);
            if (!(entity instanceof Player ep && shooter instanceof Player sp && ep.canHarmPlayer(sp)) && data.canTarget(entity)) {
               double dist = target.distanceTo(Vectors.centerOf(entity));
               if (d < 0.0 || dist < d) {
                  closest = entity;
                  d = dist;
               }
            }
         }

         if (closest != null) {
            Vec3 dst = Vectors.centerOf(closest);
            ProjectileRay ray = ProjectileRay.castTowards(projectile.ray.getShooter(), src, dst, this.speed, 0.0, this.hitRadius);
            ProjectileBehaviorFT newBehavior = new ProjectileBehaviorFT(weapon, e, behavior.isScoped());
            newBehavior.data = data.next(closest);
            ProjectileSimulator.get(world)
               .add(ray.setTrailLength(this.trailLength).setPiercing(this.piercing), newBehavior, ProjectileRenderType.FISKTAG_LASER_UNANCHORED);
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else if (name.equals("rangeOnHit") && next == JsonToken.NUMBER) {
         this.rangeOnHit = (float)in.nextDouble();
      } else if (name.equals("speed") && next == JsonToken.NUMBER) {
         this.speed = (float)in.nextDouble();
      } else if (name.equals("hitRadius") && next == JsonToken.NUMBER) {
         this.hitRadius = (float)in.nextDouble();
      } else if (name.equals("trail") && next == JsonToken.NUMBER) {
         this.trailLength = (int)in.nextDouble();
      } else if (name.equals("maxArcs") && next == JsonToken.NUMBER) {
         this.maxArcs = (int)in.nextDouble();
      } else if (name.equals("piercing") && next == JsonToken.BOOLEAN) {
         this.piercing = in.nextBoolean();
      } else {
         super.read(in, name, next);
      }
   }

   public static class ArcData {
      public final boolean firstShotHitEntity;
      public int bounces;
      public List<Integer> targetedIds;
      public List<Integer> hitIds;

      public ArcData(boolean firstShotHitEntity) {
         this.firstShotHitEntity = firstShotHitEntity;
      }

      public ImpactArc.ArcData next(Entity targeted) {
         ImpactArc.ArcData data = new ImpactArc.ArcData(this.firstShotHitEntity);
         data.targetedIds = new ArrayList<>();
         data.targetedIds.add(targeted.getId());
         data.bounces = this.bounces + 1;
         if (this.targetedIds != null) {
            data.targetedIds.addAll(this.targetedIds);
         }

         if (this.hitIds != null) {
            data.hitIds = new ArrayList<>(this.hitIds);
         }

         return data;
      }

      public boolean canTarget(Entity entity) {
         return this.targetedIds == null || !this.targetedIds.contains(entity.getId());
      }

      public boolean tryHit(Entity entity) {
         if (this.hitIds == null) {
            this.hitIds = new ArrayList<>();
            this.hitIds.add(entity.getId());
            return true;
         } else if (!this.hitIds.contains(entity.getId())) {
            this.hitIds.add(entity.getId());
            return true;
         } else {
            return false;
         }
      }
   }
}
