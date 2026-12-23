package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.level.Level;

public class EntityThrowingStar extends EntityBatarang {
   public EntityThrowingStar(Level world) {
      super(world);
      this.setSize(0.15F, 0.15F);
      this.damageProfile = DamageProfiles.THROWING_STARS;
   }

   public EntityThrowingStar(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.setSize(0.15F, 0.15F);
      this.damageProfile = DamageProfiles.THROWING_STARS;
   }

   public EntityThrowingStar(Level world, LivingEntity shooter, DamageProfile profile) {
      super(world, shooter, profile);
      this.setSize(0.15F, 0.15F);
   }

   @Override
   public float getVelocityFactor() {
      return 2.5F;
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeThrowingStarDamage(this, this.getShooter());
   }
}
