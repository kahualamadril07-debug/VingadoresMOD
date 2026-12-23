package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntitySmokePellet extends ThrowableProjectile {
   public EntitySmokePellet(Level world) {
      super(world);
      this.noClip = false;
   }

   public EntitySmokePellet(Level world, LivingEntity entity) {
      super(world, entity);
      this.noClip = false;
   }

   protected float getGravityVelocity() {
      return 0.025F;
   }

   protected float func_70182_d() {
      return 1.25F;
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         if (!this.worldObj.isRemote) {
            this.posX = mop.hitVec.xCoord;
            this.posY = mop.hitVec.yCoord;
            this.posZ = mop.hitVec.zCoord;
            SmokeExplosion.execute(this.worldObj, this.posX, this.posY, this.posZ);
            this.setDead();
         }
      }
   }
}
