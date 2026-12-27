// Port fiel de EntityEnderPearlArrow (1.7.10): flecha pérola do ender — teleporta o atirador ao impacto.
// NOTA (1.21.1): checagem de canal (func_147362_b/func_150724_d) omitida — mantida a igualdade de dimensão.
package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

public class EntityEnderPearlArrow extends EntityTrickArrow {
   public EntityEnderPearlArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected String getParticleName() {
      return "portal";
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;

      for (int i = 0; i < 5; i++) {
         this.level()
            .addParticle(
               ParticleTypes.PORTAL,
               this.getX(),
               this.getY(),
               this.getZ(),
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   @Override
   protected void onImpact(HitResult mop) {
      if (this.getArrowId() > 0) {
         if (this.level().isClientSide()) {
            for (int i = 0; i < 32; i++) {
               this.level()
                  .addParticle(
                     ParticleTypes.PORTAL,
                     this.getX(),
                     this.getY() + this.getRandom().nextDouble() * 2.0,
                     this.getZ(),
                     this.getRandom().nextGaussian(),
                     0.0,
                     this.getRandom().nextGaussian()
                  );
            }
         } else if (this.getShooter() instanceof ServerPlayer player) {
            if (player.level() == this.level()) {
               Vec3 hit = mop.getLocation();
               double x = hit != null ? hit.x : this.getX();
               double y = hit != null ? hit.y : this.getY();
               double z = hit != null ? hit.z : this.getZ();
               if (mop instanceof BlockHitResult blockHit) {
                  net.minecraft.core.Direction dir = blockHit.getDirection();
                  x += dir.getStepX() * 0.5;
                  z += dir.getStepZ() * 0.5;
                  if (dir.getStepY() < 0) {
                     y -= player.getBbHeight();
                  }
               }

               // NOTA: EnderTeleportEvent removido no NeoForge 21.1 — base EntityTeleportEvent (dano fixo 5.0)
               EntityTeleportEvent event = new EntityTeleportEvent(player, x, y, z);
               net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(event);
               if (!event.isCanceled()) {
                  if (player.isPassenger()) {
                     player.stopRiding();
                  }

                  player.teleportTo(event.getTargetX(), event.getTargetY(), event.getTargetZ());
                  player.fallDistance = 0.0F;
                  player.hurt(this.level().damageSources().fall(), 5.0F);
               }
            }
         }

         this.setArrowId(0);
      }

      super.onImpact(mop);
   }
}
