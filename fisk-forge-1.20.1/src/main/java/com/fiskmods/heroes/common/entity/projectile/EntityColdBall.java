package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityColdBall extends ThrowableProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.COLD_BALL;
   private float radius = 1.0F;

   public EntityColdBall(Level world) {
      super(world);
   }

   public EntityColdBall(Level world, LivingEntity entity, DamageProfile profile, float r) {
      super(world, entity);
      this.damageProfile = profile;
      this.radius = r;
   }

   protected float getGravityVelocity() {
      return 0.03F;
   }

   protected float func_70182_d() {
      return 1.5F;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.radius = nbt.getFloat("Radius");
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 1200) {
         this.setDead();
      }

      if (this.worldObj.isRemote) {
         float spread = 0.15F;

         for (int i = 0; i < 5; i++) {
            SHParticleType.CRYO_SMOKE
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
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote) {
         if (SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
            return;
         }

         if (mop.entityHit != null && mop.hitVec != null) {
            this.posX = mop.hitVec.xCoord;
            this.posY = mop.hitVec.yCoord;
            this.posZ = mop.hitVec.zCoord;
         }

         FreezeExplosion.create(
            this.worldObj, this.getThrower(), this.damageProfile, this.posX, this.posY, this.posZ, this.radius, true, true
         );
         this.setDead();
      }
   }
}
