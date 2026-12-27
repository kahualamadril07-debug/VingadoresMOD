// Port fiel de EntityBoxingGloveArrow (1.7.10): flecha luva de boxe — knockback extra, rebate apos o golpe.
// NOTA (1.21.1): S2BPacketChangeGameState(6) adiado (rede F7).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityBoxingGloveArrow extends EntityTrickArrow {
   public EntityBoxingGloveArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected float getGravityVelocity() {
      return (this.getArrowId() == 0 ? ArrowTypeManager.NORMAL : ArrowTypeManager.BOXING_GLOVE).getGravityFactor();
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float dmg = super.calculateDamage(entityHit);
      if (this.getArrowId() == 0) {
         dmg /= ArrowTypeManager.BOXING_GLOVE.getDamageMultiplier();
         dmg *= ArrowTypeManager.NORMAL.getDamageMultiplier();
      }

      return dmg;
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.getArrowId() > 0) {
         int k = 2;
         if (k > 0) {
            Vec3 motion = this.getDeltaMovement();
            float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
            if (velocity > 0.0F) {
               double knockback = k * 0.6F / velocity;
               entityHit.push(motion.x * knockback, motion.y * knockback, motion.z * knockback);
            }
         }
      }
   }

   @Override
   protected void onImpactEntity(EntityHitResult mop) {
      if (this.getArrowId() == 0) {
         super.onImpactEntity(mop);
      } else {
         Entity entityHit = mop.getEntity();
         if (entityHit != null) {
            float dmg = this.calculateDamage(entityHit);
            if (dmg > 0.0F) {
               if (this.isBurningInternal() && this.canTargetEntity(entityHit)) {
                  SHHelper.ignite(entityHit, 5);
               }

               if (entityHit.hurt(this.getDamageSource(entityHit), dmg)) {
                  if (entityHit instanceof LivingEntity living) {
                     this.handlePostDamageEffects(living);
                     // NOTA: S2BPacketChangeGameState(6) ao acertar jogador — rede F7
                  }

                  this.level()
                     .playSound(null, this.blockPosition(), SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 1.0F, 1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
               }
            }
         }

         Vec3 motion = this.getDeltaMovement();
         this.setDeltaMovement(motion.x * -0.1, motion.y * -0.1, motion.z * -0.1);
         this.setYRot(this.getYRot() + 180.0F);
         this.yRotO += 180.0F;
         this.ticksInAir = 0;
         this.setArrowId(0);
         this.setDamage(0.0);
         this.setKnockbackStrength(0);
         this.setCrit(false);
      }
   }
}
