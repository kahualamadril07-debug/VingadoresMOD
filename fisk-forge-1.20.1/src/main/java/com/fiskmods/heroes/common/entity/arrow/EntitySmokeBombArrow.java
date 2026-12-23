package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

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
         double x = mop.hitVec.xCoord;
         double y = mop.hitVec.yCoord;
         double z = mop.hitVec.zCoord;
         this.trigger(x, y, z);
      }

      super.onImpact(mop);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      if (super.onCaught(entity)) {
         this.trigger(this.posX, this.posY, this.posZ);
         return true;
      } else {
         return false;
      }
   }

   public void trigger(double x, double y, double z) {
      if (this.getArrowId() > 0) {
         if (!this.worldObj.isRemote) {
            SmokeExplosion.execute(this.worldObj, x, y, z);
            this.setDead();
         }

         this.setArrowId(0);
      }
   }
}
