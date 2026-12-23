package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public interface ProjectileBehavior {
   default void handleBlockCollision(SimulatedProjectile projectile, Level world, ProjectileTarget target, Vec3 direction) {
   }

   default boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return true;
   }

   default boolean handleOtherCollision(SimulatedProjectile projectile, Level world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return true;
   }

   class Damage implements ProjectileBehavior {
      protected final DamageSource source;
      protected final Entity shooter;
      protected final float damage;

      public Damage(Entity shooter, DamageSource source, float damage) {
         this.shooter = shooter;
         this.source = source;
         this.damage = damage;
      }

      @Override
      public boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
         double[] motion = null;
         if (!entity.level.isClientSide && (entity instanceof LivingEntity || entity instanceof EntityDragonPart)) {
            motion = new double[]{entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z};
         }

         if (!(entity instanceof EntityDragonPart)) {
            entity.hurtResistantTime = 0;
         } else if (((EntityDragonPart)entity).entityDragonObj instanceof Entity) {
            ((Entity)((EntityDragonPart)entity).entityDragonObj).hurtResistantTime = 0;
         }

         if (entity.hurt(this.source, this.damage) && motion != null) {
            entity.motionX = motion[0];
            entity.motionZ = motion[2];
            entity.motionY = motion[1];
         }

         return true;
      }
   }
}
