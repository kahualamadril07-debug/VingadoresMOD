// Port fiel de EntityFreezeGrenade (1.7.10): granada de congelamento (FreezeExplosion).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class EntityFreezeGrenade extends ThrowableItemProjectile {
   private DamageProfile damageProfile = DamageProfiles.FREEZE_GRENADE;

   public EntityFreezeGrenade(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   public void initGrenade(LivingEntity entity, DamageProfile profile) {
      this.setOwner(entity);
      if (profile != null) {
         this.damageProfile = profile;
      }
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.25F, 1.0F);
   }

   @Override
   protected ItemStack getDefaultItem() {
      return ItemStack.EMPTY;
   }

   @Override
   protected float getGravity() {
      return 0.05F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (this.tickCount > 1200) {
         this.discard();
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (!this.level().isClientSide()) {
         if (SHHelper.shouldIgnoreCollision(this.level(), result)) {
            return;
         }

         this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
         FreezeExplosion.create(
            this.level(), this.getOwner(), this.damageProfile, this.getX(), this.getY(), this.getZ(), 3.0F, true, true
         );
         this.discard();
      }
   }
}
