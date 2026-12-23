package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.level.Level;

public class EntityGrossArrow extends EntityTrickArrow {
   public EntityGrossArrow(Level world) {
      super(world);
   }

   public EntityGrossArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrossArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityGrossArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      entityHit.addPotionEffect(new MobEffectInstance(MobEffect.confusion.id, 180, 0));
   }
}
