package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBlazeArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityBlazeArrow(World world) {
      super(world);
   }

   public EntityBlazeArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBlazeArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityBlazeArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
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
               this.field_70165_t,
               this.field_70163_u,
               this.field_70161_v,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread,
               (this.field_70146_Z.nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return super.getDamageSource(entity).func_76361_j();
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      ModifierMetalSkin.HeatSource.BLAZE_ARROW.applyHeatWithNotify(entityHit);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      int i = -1;
      if (mop.field_72308_g != null) {
         i = Vars.METAL_HEAT_COOLDOWN.get(mop.field_72308_g);
         Vars.METAL_HEAT_COOLDOWN.set(mop.field_72308_g, (short)1);
      }

      super.onImpactEntity(mop);
      if (i != -1) {
         Vars.METAL_HEAT_COOLDOWN.set(mop.field_72308_g, (short)i);
      }
   }

   @Override
   public boolean canPierceDurability(EntityLivingBase entity) {
      return Modifier.METAL_SKIN.test(entity);
   }
}
