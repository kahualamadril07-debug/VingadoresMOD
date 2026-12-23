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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityFireballArrow extends EntityTrickArrow {
   public EntityFireballArrow(World world) {
      super(world);
   }

   public EntityFireballArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireballArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireballArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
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
               this.field_70165_t,
               this.field_70163_u,
               this.field_70161_v,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeFireballDamage(this, this.getShooter());
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      SHHelper.ignite(entityHit, 3);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      boolean flag = this.getArrowId() > 0;
      super.onImpact(mop);
      if (flag) {
         Vec3 v = mop.field_72307_f;
         if (v == null) {
            v = Vectors.centerOf(this);
         }

         if (!this.field_70170_p.field_72995_K) {
            Hero hero = HeroTracker.get(this.getShooter());
            float radius = Rule.RADIUS_FIREBALLARROW.get(this.getShooter(), hero);
            float dmg = Rule.DMG_FIREBALLARROW.get(this.getShooter(), hero);

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.field_70170_p, v.field_72450_a, v.field_72448_b, v.field_72449_c, radius)) {
               if (entity != this.getShooter() && entity != mop.field_72308_g) {
                  float f = FiskMath.getScaledDistance(v, Vectors.centerOf(entity), radius);
                  if (entity.func_70097_a(ModDamageSources.causeFireballDamage(this, this.getShooter()), Math.max(dmg * f, 1.0F))) {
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
                     v.field_72450_a + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                     v.field_72448_b + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                     v.field_72449_c + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                     (this.field_70146_Z.nextFloat() - 0.5F) * spread1,
                     (this.field_70146_Z.nextFloat() - 0.5F) * spread1,
                     (this.field_70146_Z.nextFloat() - 0.5F) * spread1
                  );
            }

            this.field_70170_p.func_72869_a("largeexplode", v.field_72450_a, v.field_72448_b, v.field_72449_c, 0.0, 0.0, 0.0);
         }

         this.func_85030_a(SHSounds.ENTITY_FIREBALL_EXPLODE.toString(), 1.5F, 0.9F);
         this.setArrowId(0);
      }
   }
}
