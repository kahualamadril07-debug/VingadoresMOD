package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityBoxingGloveArrow extends EntityTrickArrow {
   public EntityBoxingGloveArrow(Level world) {
      super(world);
   }

   public EntityBoxingGloveArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBoxingGloveArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityBoxingGloveArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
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
            float velocity = Mth.sqrt(
               this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
            );
            if (velocity > 0.0F) {
               double knockback = k * 0.6F / velocity;
               entityHit.push(this.getDeltaMovement().x * knockback, this.getDeltaMovement().y * knockback, this.getDeltaMovement().z * knockback);
            }
         }
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (this.getArrowId() == 0) {
         super.onImpactEntity(mop);
      } else {
         if (mop.entityHit != null) {
            this.owner = this.getShooter();
            float dmg = this.calculateDamage(mop.entityHit);
            if (dmg > 0.0F) {
               if (this.isBurningInternal() && this.canTargetEntity(mop.entityHit)) {
                  SHHelper.ignite(mop.entityHit, 5);
               }

               if (mop.entityHit.hurt(this.getDamageSource(mop.entityHit), dmg)) {
                  if (mop.entityHit instanceof LivingEntity) {
                     this.handlePostDamageEffects((LivingEntity)mop.entityHit);
                     if (this.owner instanceof ServerPlayer && mop.entityHit != this.owner && mop.entityHit instanceof Player) {
                        ((ServerPlayer)this.owner).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                     }
                  }

                  this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
               }
            }
         }

         this.getDeltaMovement().x *= -0.1F;
         this.getDeltaMovement().y *= -0.1F;
         this.getDeltaMovement().z *= -0.1F;
         this.yRot += 180.0F;
         this.yRotO += 180.0F;
         this.ticksInAir = 0;
         this.setArrowId(0);
         this.setDamage(0.0);
         this.setKnockbackStrength(0);
         this.setIsCritical(false);
      }
   }
}
