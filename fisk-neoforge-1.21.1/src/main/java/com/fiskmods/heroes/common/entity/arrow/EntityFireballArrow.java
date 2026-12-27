// Port fiel de EntityFireballArrow (1.7.10): flecha bola de fogo — explosão de dano no impacto.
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
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityFireballArrow extends EntityTrickArrow {
   public EntityFireballArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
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
               (this.getRandom().nextFloat() - 0.5F) * spread,
               (this.getRandom().nextFloat() - 0.5F) * spread,
               (this.getRandom().nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeFireballDamage(this, this.getShooter());
   }

   @Override
   protected void handlePostDamageEffects(net.minecraft.world.entity.LivingEntity entityHit) {
      SHHelper.ignite(entityHit, 3);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpact(HitResult mop) {
      boolean flag = this.getArrowId() > 0;
      super.onImpact(mop);
      if (flag) {
         Vec3 v = mop.getLocation() != null ? mop.getLocation() : Vectors.centerOf(this);
         Entity hitEntity = mop instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;

         if (!this.level().isClientSide()) {
            Hero hero = this.getShooter() instanceof net.minecraft.world.entity.player.Player player ? HeroTracker.get(player) : null;
            float radius = Rule.RADIUS_FIREBALLARROW.get(this.getShooter(), hero);
            float dmg = Rule.DMG_FIREBALLARROW.get(this.getShooter(), hero);

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.level(), v.x, v.y, v.z, radius)) {
               if (entity != this.getShooter() && entity != hitEntity) {
                  float f = (float)FiskMath.getScaledDistance(v, Vectors.centerOf(entity), radius);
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
                     v.x + (this.getRandom().nextFloat() - 0.5F) * spread,
                     v.y + (this.getRandom().nextFloat() - 0.5F) * spread,
                     v.z + (this.getRandom().nextFloat() - 0.5F) * spread,
                     (this.getRandom().nextFloat() - 0.5F) * spread1,
                     (this.getRandom().nextFloat() - 0.5F) * spread1,
                     (this.getRandom().nextFloat() - 0.5F) * spread1
                  );
            }

            this.level().addParticle(ParticleTypes.EXPLOSION, v.x, v.y, v.z, 0.0, 0.0, 0.0);
         }

         this.level().playSound(null, this.blockPosition(), SHSounds.ENTITY_FIREBALL_EXPLODE.getEvent(), SoundSource.PLAYERS, 1.5F, 0.9F);
         this.setArrowId(0);
      }
   }
}
