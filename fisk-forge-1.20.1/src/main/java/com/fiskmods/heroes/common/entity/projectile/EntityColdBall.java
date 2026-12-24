package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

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

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.radius = nbt.getFloat("Radius");
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.tickCount > 1200) {
         this.discard();
      }

      if (this.level.isClientSide) {
         float spread = 0.15F;

         for (int i = 0; i < 5; i++) {
            SHParticleType.CRYO_SMOKE
               .spawn(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread
               );
         }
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
            this.level, this.getThrower(), this.damageProfile, this.getX(), this.getY(), this.getZ(), this.radius, true, true
         );
         this.discard();
      }
   }
}
