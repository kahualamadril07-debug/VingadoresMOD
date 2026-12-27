// Port fiel de EntityExplosiveArrow (1.7.10): flecha explosiva — explode no impacto/aparada.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class EntityExplosiveArrow extends EntityTrickArrow {
   public EntityExplosiveArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void onImpact(HitResult mop) {
      super.onImpact(mop);
      this.trigger();
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      this.trigger();
      return true;
   }

   public void trigger() {
      if (!this.level().isClientSide()) {
         this.level()
            .explode(this.getShooter(), this.getX(), this.getY(), this.getZ(), Rule.RADIUS_EXPLOSIVEARROW.getHero(this.getShooter()), false, Level.ExplosionInteraction.BLOCK);
         this.discard();
      }
   }
}
