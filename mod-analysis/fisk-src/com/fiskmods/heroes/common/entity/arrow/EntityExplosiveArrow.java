package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityExplosiveArrow extends EntityTrickArrow {
   public EntityExplosiveArrow(World world) {
      super(world);
   }

   public EntityExplosiveArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityExplosiveArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityExplosiveArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      super.onImpact(mop);
      this.trigger();
   }

   @Override
   public boolean onCaught(EntityLivingBase entity) {
      this.trigger();
      return true;
   }

   public void trigger() {
      if (!this.field_70170_p.field_72995_K) {
         this.field_70170_p
            .func_72876_a(
               this.getShooter(), this.field_70165_t, this.field_70163_u, this.field_70161_v, Rule.RADIUS_EXPLOSIVEARROW.getHero(this.getShooter()), false
            );
         this.func_70106_y();
      }
   }
}
