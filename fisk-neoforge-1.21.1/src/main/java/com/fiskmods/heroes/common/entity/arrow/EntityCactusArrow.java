// Port fiel de EntityCactusArrow (1.7.10): flecha cacto — explode em espinhos + explosao no impacto.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class EntityCactusArrow extends EntityTrickArrow {
   public EntityCactusArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void onImpact(HitResult mop) {
      super.onImpact(mop);
      this.createExplosion();
   }

   public void createExplosion() {
      if (!this.level().isClientSide()) {
         int j = 20 + this.getRandom().nextInt(2);

         for (int i = 0; i < j; i++) {
            EntityCactusSpike entity;
            if (this.getShooter() instanceof LivingEntity shooter) {
               entity = new EntityCactusSpike(this.level(), shooter, DamageProfiles.SPIKE);
            } else {
               entity = new EntityCactusSpike(com.fiskmods.heroes.common.entity.SHEntities.CACTUS_SPIKE.get(), this.level());
            }

            float multiplier = 0.2F;
            float divider = 0.05F;
            entity.setDeltaMovement(
               (this.getX() - this.xo) / divider + (this.getRandom().nextDouble() * 2.0 - 1.0) * multiplier,
               (this.getY() - this.yo) / divider + (this.getRandom().nextDouble() * 2.0 - 1.0) * multiplier,
               (this.getZ() - this.zo) / divider + (this.getRandom().nextDouble() * 2.0 - 1.0) * multiplier
            );
            entity.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(entity);
         }

         this.level().explode(this.getShooter(), this.getX(), this.getY(), this.getZ(), 1.999F, false, Level.ExplosionInteraction.BLOCK);
         this.discard();
      }
   }
}
