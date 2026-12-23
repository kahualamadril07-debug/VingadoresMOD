package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityFreezeGrenade extends ThrowableProjectile {
   private DamageProfile damageProfile = DamageProfiles.FREEZE_GRENADE;

   public EntityFreezeGrenade(Level world) {
      super(world);
   }

   public EntityFreezeGrenade(Level world, LivingEntity entity, DamageProfile profile) {
      super(world, entity);
      this.damageProfile = profile;
   }

   protected float getGravityVelocity() {
      return 0.05F;
   }

   protected float func_70182_d() {
      return 1.25F;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 1200) {
         this.setDead();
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
            this.worldObj, this.getThrower(), this.damageProfile, this.posX, this.posY, this.posZ, 3.0F, true, true
         );
         this.setDead();
      }
   }
}
