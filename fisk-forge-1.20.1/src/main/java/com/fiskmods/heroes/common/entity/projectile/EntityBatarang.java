package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityEnderman;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.S2BPacketChangeGameState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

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
         this.spinTime = this.spinTime + this.rand.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         this.spinTime = this.spinTime
            + Mth.sqrt_double(
               this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
            );
      }
   }

   @Override
   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   @Override
   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeBatarangDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float velocity = Mth.sqrt_double(
         this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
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

               this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
               if (!(mop.entityHit instanceof EntityEnderman)) {
                  this.setDead();
               }
            } else {
               this.motionX *= -0.1;
               this.motionY *= -0.1;
               this.motionZ *= -0.1;
               this.rotationYaw += 180.0F;
               this.prevRotationYaw += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }
}
