package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityThrowingStar extends EntityBatarang {
   public EntityThrowingStar(World world) {
      super(world);
      this.func_70105_a(0.15F, 0.15F);
      this.damageProfile = DamageProfiles.THROWING_STARS;
   }

   public EntityThrowingStar(World world, double x, double y, double z) {
      super(world, x, y, z);
      this.func_70105_a(0.15F, 0.15F);
      this.damageProfile = DamageProfiles.THROWING_STARS;
   }

   public EntityThrowingStar(World world, EntityLivingBase shooter, DamageProfile profile) {
      super(world, shooter, profile);
      this.func_70105_a(0.15F, 0.15F);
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
