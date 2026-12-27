// Port fiel de EntityBatarang (1.7.10): projétil giratório com perfil de dano próprio.
// NOTA (1.21.1): gravidade custom (0.03) compensada pós-tick (precedente F6y);
// S2BPacketChangeGameState (rede F7) adiado.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityBatarang extends EntityProjectile {
   public DamageProfile damageProfile = DamageProfiles.BATARANG;
   public float spinTime;
   public float prevSpinTime;

   public EntityBatarang(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   public float getVelocityFactor() {
      return 3.5F;
   }

   protected float getGravityVelocity() {
      return 0.03F;
   }

   @Override
   protected int getLifespan() {
      return 100;
   }

   @Override
   public void tick() {
      super.tick();
      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.getRandom().nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         Vec3 motion = this.getDeltaMovement();
         this.spinTime = this.spinTime + Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      }

      // fiel: gravidade custom do 1.7 compensada (vanilla 0.05 -> 0.03)
      if (!this.inGround) {
         Vec3 dm = this.getDeltaMovement();
         this.setDeltaMovement(dm.x, dm.y + (0.05F - this.getGravityVelocity()), dm.z);
      }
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
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeBatarangDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      Vec3 motion = this.getDeltaMovement();
      float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      Entity entityHit = result.getEntity();
      if (entityHit != null) {
         float dmg = this.calculateDamage(entityHit);
         if (dmg > 0.0F) {
            if (this.damageProfile.apply(entityHit, this.getShooter(), this.getDamageSource(entityHit), dmg, false)) {
               // NOTA: S2BPacketChangeGameState(6) ao acertar jogador — rede F7
               this.playSound(SoundEvents.ARROW_HIT, 1.0F, 1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
               if (!(entityHit instanceof net.minecraft.world.entity.monster.EnderMan)) {
                  this.discard();
               }
            } else {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x * -0.1, motion.y * -0.1, motion.z * -0.1);
               this.setYRot(this.getYRot() + 180.0F);
               this.setXRot(this.getXRot() + 180.0F);
               this.inGroundTime = 0;
            }
         }
      }
   }
}
