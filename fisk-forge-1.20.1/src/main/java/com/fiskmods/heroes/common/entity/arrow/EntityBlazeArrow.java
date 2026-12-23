package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityBlazeArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityBlazeArrow(Level world) {
      super(world);
   }

   public EntityBlazeArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBlazeArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityBlazeArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected boolean shouldSpawnParticles() {
      return true;
   }

   @Override
   protected void spawnTrailingParticles() {
      float spread = 0.1F;

      for (int i = 0; i < 3; i++) {
         SHParticleType.SHORT_FLAME
            .spawn(
               this.posX,
               this.posY,
               this.posZ,
               (this.rand.nextFloat() - 0.5F) * spread,
               (this.rand.nextFloat() - 0.5F) * spread,
               (this.rand.nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return super.getDamageSource(entity).setFireDamage();
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      ModifierMetalSkin.HeatSource.BLAZE_ARROW.applyHeatWithNotify(entityHit);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      int i = -1;
      if (mop.entityHit != null) {
         i = Vars.METAL_HEAT_COOLDOWN.get(mop.entityHit);
         Vars.METAL_HEAT_COOLDOWN.set(mop.entityHit, (short)1);
      }

      super.onImpactEntity(mop);
      if (i != -1) {
         Vars.METAL_HEAT_COOLDOWN.set(mop.entityHit, (short)i);
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return Modifier.METAL_SKIN.test(entity);
   }
}
