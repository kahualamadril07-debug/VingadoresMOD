package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityBatarang extends EntityProjectile {
   public DamageProfile damageProfile = DamageProfiles.BATARANG;
   public float spinTime;
   public float prevSpinTime;

   public EntityBatarang(Level world) {
      super(world);
   }

   public EntityBatarang(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityBatarang(Level world, LivingEntity shooter, DamageProfile profile) {
      super(world, shooter);
      this.damageProfile = profile;
   }

   @Override
   public float getVelocityFactor() {
      return 3.5F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.03F;
   }

   @Override
   protected int getLifespan() {
      return 100;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.random.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         this.spinTime = this.spinTime
            + Mth.sqrt(
               this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
            );
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeBatarangDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.entityHit != null) {
         float dmg = this.calculateDamage(mop.entityHit);
         if (dmg > 0.0F) {
            if (this.damageProfile
               .apply(mop.entityHit, this.getShooter(), (DamageSource & IExtendedDamage)this.getDamageSource(mop.entityHit), dmg, false)) {
               if (mop.entityHit instanceof LivingEntity
                  && this.getShooter() instanceof ServerPlayer
                  && mop.entityHit != this.getShooter()
                  && mop.entityHit instanceof Player) {
                  ((ServerPlayer)this.getShooter()).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
               }

               this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
               if (!(mop.entityHit instanceof EnderMan)) {
                  this.discard();
               }
            } else {
               this.getDeltaMovement().x *= -0.1;
               this.getDeltaMovement().y *= -0.1;
               this.getDeltaMovement().z *= -0.1;
               this.yRot += 180.0F;
               this.yRotO += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }
}
