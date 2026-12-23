package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.level.Level;

public class EntityCarrotArrow extends EntityTrickArrow {
   public EntityCarrotArrow(Level world) {
      super(world);
   }

   public EntityCarrotArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityCarrotArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityCarrotArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeCarrowDamage(this, this.getShooter());
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      entityHit.addPotionEffect(new MobEffectInstance(MobEffect.nightVision.id, 1200, 0));
   }
}
