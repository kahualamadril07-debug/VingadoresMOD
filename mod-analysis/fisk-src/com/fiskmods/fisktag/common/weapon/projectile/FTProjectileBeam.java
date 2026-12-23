package com.fiskmods.fisktag.common.weapon.projectile;

import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageLaserImpact;
import com.fiskmods.fisktag.common.projectile.behavior.ProjectileBehaviorFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.fisktag.common.weapon.projectile.impact.Impact;
import com.fiskmods.fisktag.common.weapon.projectile.impact.ImpactType;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class FTProjectileBeam implements FTProjectile, FTProjectileBeamType {
   protected float range = 128.0F;
   protected float speed = 7.0F;
   protected float hitRadius = 0.1F;
   protected int trailLength = 2;
   protected boolean piercing;
   protected Impact impact = ImpactType.NORMAL.impact.get();

   public FTProjectileBeam() {
   }

   @Override
   public void shoot(EntityLivingBase entity, FiskTagWeapon weapon, ProjectileEntry e, Vec3 src, Vec3 dir, float charge) {
      if (!entity.field_70170_p.field_72995_K) {
         Vec3 dst = Vectors.add(src, Vectors.multiply(dir, this.range));
         ProjectileRay ray = ProjectileRay.castTowards(entity, src, dst, this.speed, 0.0, this.hitRadius);
         ProjectileBehavior behavior = new ProjectileBehaviorFT(weapon, e, entity, charge);
         ProjectileSimulator.get(entity.field_70170_p)
            .add(ray.setTrailLength(this.trailLength).setPiercing(this.piercing), behavior, ProjectileRenderType.FISKTAG_LASER);
      }
   }

   @Override
   public void shoot(Entity entity, FiskTagWeapon weapon, ProjectileEntry e, Vec3 src, Vec3 dir, ProjectileBehaviorFT behavior) {
      Vec3 dst = Vectors.add(src, Vectors.multiply(dir, this.range));
      ProjectileRay ray = ProjectileRay.castTowards(entity, src, dst, this.speed, 0.0, this.hitRadius);
      ProjectileSimulator.get(entity.field_70170_p)
         .add(ray.setTrailLength(this.trailLength).setPiercing(this.piercing), behavior, ProjectileRenderType.FISKTAG_LASER_UNANCHORED);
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
      if (!this.impact.handleEntityCollision(projectile, weapon, e, behavior, entity, hitVec, direction, sideHit)) {
         return false;
      }

      if (!entity.field_70170_p.field_72995_K && FTHelper.isGameInProgress(entity.field_70170_p)) {
         int damage = Math.round(10 * weapon.calculateDamage(behavior));
         FTNetworkManager.wrapper.sendToDimension(new MessageLaserImpact(projectile.ray.getShooter(), hitVec, direction, damage), entity.field_71093_bK);
      }

      return true;
   }

   @Override
   public boolean handleOtherCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      World world,
      Object obj,
      Vec3 hitVec,
      Vec3 direction,
      int sideHit
   ) {
      if (!this.impact.handleOtherCollision(projectile, weapon, e, behavior, world, obj, hitVec, direction, sideHit)) {
         return false;
      }

      if (!world.field_72995_K && FTHelper.isGameInProgress(world)) {
         int damage = Math.round(10 * weapon.calculateDamage(behavior));
         FTNetworkManager.wrapper
            .sendToDimension(new MessageLaserImpact(projectile.ray.getShooter(), hitVec, direction, damage), world.field_73011_w.field_76574_g);
      }

      return true;
   }

   @Override
   public void handleBlockCollision(
      SimulatedProjectile projectile,
      FiskTagWeapon weapon,
      ProjectileEntry e,
      ProjectileBehaviorFT behavior,
      World world,
      ProjectileTarget target,
      Vec3 direction
   ) {
      this.impact.handleBlockCollision(projectile, weapon, e, behavior, world, target, direction);
      if (!world.field_72995_K && FTHelper.isGameInProgress(world)) {
         Block block = world.func_147439_a(target.blockPos.x, target.blockPos.y, target.blockPos.z);
         if (block == FTBlocks.barrier) {
            return;
         }

         int damage = Math.round(10 * weapon.calculateDamage(behavior));
         FTNetworkManager.wrapper
            .sendToDimension(new MessageLaserImpact(projectile.ray.getShooter(), target, direction, damage), world.field_73011_w.field_76574_g);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else if (name.equals("speed") && next == JsonToken.NUMBER) {
         this.speed = (float)in.nextDouble();
      } else if (name.equals("hitRadius") && next == JsonToken.NUMBER) {
         this.hitRadius = (float)in.nextDouble();
      } else if (name.equals("trail") && next == JsonToken.NUMBER) {
         this.trailLength = (int)in.nextDouble();
      } else if (name.equals("piercing") && next == JsonToken.BOOLEAN) {
         this.piercing = in.nextBoolean();
      } else if (name.equals("impact")) {
         this.impact = Impact.read(in);
      } else {
         in.skipValue();
      }
   }
}
