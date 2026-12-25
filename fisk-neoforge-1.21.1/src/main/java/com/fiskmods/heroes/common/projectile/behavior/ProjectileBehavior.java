package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ProjectileBehavior (1.7.10): comportamento de projéteis simulados — interface
 * original integral + inner class Damage (comportamento de dano original).
 */
public interface ProjectileBehavior {
   default void handleBlockCollision(SimulatedProjectile projectile, Level world, ProjectileTarget target, Vec3 direction) {
   }

   default boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return true;
   }

   default boolean handleOtherCollision(SimulatedProjectile projectile, Level world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return true;
   }

   // fiel: inner class Damage — aplica dano preservando o movimento (lógica original integral)
   class Damage implements ProjectileBehavior {
      protected final net.minecraft.world.damagesource.DamageSource source;
      protected final Entity shooter;
      protected final float damage;

      public Damage(Entity shooter, net.minecraft.world.damagesource.DamageSource source, float damage) {
         this.shooter = shooter;
         this.source = source;
         this.damage = damage;
      }

      @Override
      public boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
         double[] motion = null;
         if (!entity.level().isClientSide && (entity instanceof LivingEntity || entity instanceof EnderDragonPart)) {
            motion = new double[]{entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z};
         }

         if (!(entity instanceof EnderDragonPart)) {
            entity.invulnerableTime = 0;
         } else if (((EnderDragonPart)entity).getParent() instanceof Entity) {
            ((Entity)((EnderDragonPart)entity).getParent()).invulnerableTime = 0;
         }

         if (entity.hurt(this.source, this.damage) && motion != null) {
            entity.setDeltaMovement(motion[0], motion[1], motion[2]);
         }

         return true;
      }
   }
}
