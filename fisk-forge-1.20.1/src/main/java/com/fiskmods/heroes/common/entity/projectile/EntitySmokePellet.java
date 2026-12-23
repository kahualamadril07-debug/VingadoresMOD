package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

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
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         if (!this.level.isClientSide) {
            this.posX = mop.hitVec.x;
            this.posY = mop.hitVec.y;
            this.posZ = mop.hitVec.z;
            SmokeExplosion.execute(this.level, this.getX(), this.getY(), this.getZ());
            this.discard();
         }
      }
   }
}
