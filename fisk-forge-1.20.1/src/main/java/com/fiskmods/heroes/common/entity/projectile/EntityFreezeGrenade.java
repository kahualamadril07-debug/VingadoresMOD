package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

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

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.tickCount > 1200) {
         this.discard();
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!this.level.isClientSide) {
         if (SHHelper.shouldIgnoreCollision(this.level, mop)) {
            return;
         }

         if (mop.entityHit != null && mop.hitVec != null) {
            this.posX = mop.hitVec.x;
            this.posY = mop.hitVec.y;
            this.posZ = mop.hitVec.z;
         }

         FreezeExplosion.create(
            this.level, this.getThrower(), this.damageProfile, this.getX(), this.getY(), this.getZ(), 3.0F, true, true
         );
         this.discard();
      }
   }
}
