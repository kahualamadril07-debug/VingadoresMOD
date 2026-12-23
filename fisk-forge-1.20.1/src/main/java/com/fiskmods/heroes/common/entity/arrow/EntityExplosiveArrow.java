package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.Rule;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityExplosiveArrow extends EntityTrickArrow {
   public EntityExplosiveArrow(Level world) {
      super(world);
   }

   public EntityExplosiveArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityExplosiveArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityExplosiveArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      super.onImpact(mop);
      this.trigger();
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      this.trigger();
      return true;
   }

   public void trigger() {
      if (!this.worldObj.isRemote) {
         this.worldObj
            .createExplosion(
               this.getShooter(), this.posX, this.posY, this.posZ, Rule.RADIUS_EXPLOSIVEARROW.getHero(this.getShooter()), false
            );
         this.setDead();
      }
   }
}
