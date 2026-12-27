// Port fiel de EntityPhantomArrow (1.7.10): flecha fantasma — supressor de fase no alvo.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityPhantomArrow extends EntityTrickArrow {
   public EntityPhantomArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (!this.level().isClientSide()) {
         StatusEffect.add(entityHit, StatEffect.PHASE_SUPPRESSANT, Rule.TICKS_PHANTOMARROW.getHero(this.getShooter()), 0);
      }
   }
}
