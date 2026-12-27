// Port fiel de EntityGrossArrow (1.7.10): flecha nojenta — náusea no alvo.
package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityGrossArrow extends EntityTrickArrow {
   public EntityGrossArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      entityHit.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 180, 0));
   }
}
