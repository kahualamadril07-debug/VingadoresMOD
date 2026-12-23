package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface ProjectileBehavior {
   default void handleBlockCollision(SimulatedProjectile projectile, World world, ProjectileTarget target, Vec3 direction) {
   }

   default boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return true;
   }

   default boolean handleOtherCollision(SimulatedProjectile projectile, World world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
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
         if (!entity.field_70170_p.field_72995_K && (entity instanceof EntityLivingBase || entity instanceof EntityDragonPart)) {
            motion = new double[]{entity.field_70159_w, entity.field_70181_x, entity.field_70179_y};
         }

         if (!(entity instanceof EntityDragonPart)) {
            entity.field_70172_ad = 0;
         } else if (((EntityDragonPart)entity).field_70259_a instanceof Entity) {
            ((Entity)((EntityDragonPart)entity).field_70259_a).field_70172_ad = 0;
         }

         if (entity.func_70097_a(this.source, this.damage) && motion != null) {
            entity.field_70159_w = motion[0];
            entity.field_70179_y = motion[2];
            entity.field_70181_x = motion[1];
         }

         return true;
      }
   }
}
