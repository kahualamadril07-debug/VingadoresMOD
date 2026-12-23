package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityCactusSpike extends ThrowableProjectile implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.SPIKE;

   public EntityCactusSpike(Level world) {
      super(world);
      this.setSize(0.1F, 0.1F);
   }

   public EntityCactusSpike(Level world, LivingEntity entity, DamageProfile profile) {
      super(world, entity);
      this.setSize(0.1F, 0.1F);
      this.damageProfile = profile;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 200) {
         this.setDead();
      }
   }

   protected float getGravityVelocity() {
      return 0.0175F;
   }

   protected float func_70182_d() {
      return 4.5F;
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

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         Entity entity = mop.entityHit;
         if (entity != null) {
            if (this.rand.nextBoolean()) {
               entity.hurtResistantTime = 0;
            }

            if (!this.damageProfile.apply(entity, this.getThrower(), ModDamageSources.causeSpikeDamage(this, this.getThrower()), false)) {
               return;
            }
         }

         this.setDead();
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return false;
   }
}
