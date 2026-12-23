package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityPhantomArrow extends EntityTrickArrow {
   public EntityPhantomArrow(Level world) {
      super(world);
   }

   public EntityPhantomArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityPhantomArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityPhantomArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (!this.worldObj.isRemote) {
         StatusEffect.add(entityHit, StatEffect.PHASE_SUPPRESSANT, Rule.TICKS_PHANTOMARROW.getHero(this.getShooter()), 0);
      }
   }
}
