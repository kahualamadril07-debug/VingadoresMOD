package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityTutridiumArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityTutridiumArrow(Level world) {
      super(world);
   }

   public EntityTutridiumArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityTutridiumArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityTutridiumArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (!this.worldObj.isRemote) {
         StatusEffect.add(entityHit, StatEffect.TUTRIDIUM_POISON, Rule.TICKS_TUTRIDIUMARROW.getHero(this.getShooter()), 0);
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }
}
