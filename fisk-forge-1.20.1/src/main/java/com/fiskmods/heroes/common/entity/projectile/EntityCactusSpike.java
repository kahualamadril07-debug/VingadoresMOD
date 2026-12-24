package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityCactusSpike extends ThrowableProjectile implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.SPIKE;

   public EntityCactusSpike(Level world) {
      super(world);
      this.refreshDimensions(0.1F, 0.1F);
   }

   public EntityCactusSpike(Level world, LivingEntity entity, DamageProfile profile) {
      super(world, entity);
      this.refreshDimensions(0.1F, 0.1F);
      this.damageProfile = profile;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.tickCount > 200) {
         this.discard();
      }
   }

   protected float getGravityVelocity() {
      return 0.0175F;
   }

   protected float func_70182_d() {
      return 4.5F;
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

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         Entity entity = mop.entityHit;
         if (entity != null) {
            if (this.random.nextBoolean()) {
               entity.hurtResistantTime = 0;
            }

            if (!this.damageProfile.apply(entity, this.getThrower(), ModDamageSources.causeSpikeDamage(this, this.getThrower()), false)) {
               return;
            }
         }

         this.discard();
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return false;
   }
}
