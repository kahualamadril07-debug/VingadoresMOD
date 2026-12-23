package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntitySmokeBombArrow extends EntityTrickArrow {
   public EntitySmokeBombArrow(Level world) {
      super(world);
   }

   public EntitySmokeBombArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntitySmokeBombArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntitySmokeBombArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (mop.hitVec != null) {
         double x = mop.hitVec.x;
         double y = mop.hitVec.y;
         double z = mop.hitVec.z;
         this.trigger(x, y, z);
      }

      super.onImpact(mop);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      if (super.onCaught(entity)) {
         this.trigger(this.getX(), this.getY(), this.getZ());
         return true;
      } else {
         return false;
      }
   }

   public void trigger(double x, double y, double z) {
      if (this.getArrowId() > 0) {
         if (!this.level.isClientSide) {
            SmokeExplosion.execute(this.level, x, y, z);
            this.discard();
         }

         this.setArrowId(0);
      }
   }
}
