// Port fiel de EntityTutridiumArrow (1.7.10): flecha tutridium — veneno tutridium no alvo.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityTutridiumArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityTutridiumArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (!this.level().isClientSide()) {
         StatusEffect.add(entityHit, StatEffect.TUTRIDIUM_POISON, Rule.TICKS_TUTRIDIUMARROW.getHero(this.getShooter()), 0);
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }
}
