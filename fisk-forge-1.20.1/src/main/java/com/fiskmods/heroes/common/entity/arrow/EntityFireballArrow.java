package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityFireballArrow extends EntityTrickArrow {
   public EntityFireballArrow(Level world) {
      super(world);
   }

   public EntityFireballArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireballArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireballArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected boolean shouldSpawnParticles() {
      return true;
   }

   @Override
   protected void spawnTrailingParticles() {
      float spread = 0.2F;

      for (int i = 0; i < 3; i++) {
         SHParticleType.SHORT_FLAME
            .spawn(
               this.getX(),
               this.getY(),
               this.getZ(),
               (this.random.nextFloat() - 0.5F) * spread,
               (this.random.nextFloat() - 0.5F) * spread,
               (this.random.nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeFireballDamage(this, this.getShooter());
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      SHHelper.ignite(entityHit, 3);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      boolean flag = this.getArrowId() > 0;
      super.onImpact(mop);
      if (flag) {
         Vec3 v = mop.hitVec;
         if (v == null) {
            v = Vectors.centerOf(this);
         }

         if (!this.level.isClientSide) {
            Hero hero = HeroTracker.get(this.getShooter());
            float radius = Rule.RADIUS_FIREBALLARROW.get(this.getShooter(), hero);
            float dmg = Rule.DMG_FIREBALLARROW.get(this.getShooter(), hero);

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.level, v.x, v.y, v.z, radius)) {
               if (entity != this.getShooter() && entity != mop.entityHit) {
                  float f = FiskMath.getScaledDistance(v, Vectors.centerOf(entity), radius);
                  if (entity.hurt(ModDamageSources.causeFireballDamage(this, this.getShooter()), Math.max(dmg * f, 1.0F))) {
                     SHHelper.ignite(entity, 3);
                  }
               }
            }
         } else {
            float spread = 1.5F;
            float spread1 = 0.5F;

            for (int i = 0; i < 100; i++) {
               SHParticleType.SHORT_FLAME
                  .spawn(
                     v.x + (this.random.nextFloat() - 0.5F) * spread,
                     v.y + (this.random.nextFloat() - 0.5F) * spread,
                     v.z + (this.random.nextFloat() - 0.5F) * spread,
                     (this.random.nextFloat() - 0.5F) * spread1,
                     (this.random.nextFloat() - 0.5F) * spread1,
                     (this.random.nextFloat() - 0.5F) * spread1
                  );
            }

            this.level.spawnParticle("largeexplode", v.x, v.y, v.z, 0.0, 0.0, 0.0);
         }

         this.playSound(SHSounds.ENTITY_FIREBALL_EXPLODE.toString(), 1.5F, 0.9F);
         this.setArrowId(0);
      }
   }
}
