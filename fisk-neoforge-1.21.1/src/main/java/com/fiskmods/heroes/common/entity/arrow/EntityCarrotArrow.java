// Port fiel de EntityCarrotArrow (1.7.10): flecha cenoura — visão noturna no alvo.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityCarrotArrow extends EntityTrickArrow {
   public EntityCarrotArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeCarrowDamage(this, this.getShooter());
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      entityHit.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
   }
}
