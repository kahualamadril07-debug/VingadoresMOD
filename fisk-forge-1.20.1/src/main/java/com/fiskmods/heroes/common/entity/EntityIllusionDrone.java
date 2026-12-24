package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.world.sfx.SFXBulletImpact;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityIllusionDrone extends FlyingMob implements Enemy, OwnableEntity, IEntityAdditionalSpawnData, INonBreathing {
   private final EntityContainer<LivingEntity> targetContainer = new EntityContainer(LivingEntity.class, this);
   private DamageProfile damageProfile = DamageProfiles.ILLUSION_DRONE;
   private LivingEntity ownerEntity;
   public int cloakTimer;
   public int shootCooldown;
   public int shootTimer;
   public float shootingTimer;
   public float prevShootingTimer;

   public EntityIllusionDrone(Level world) {
      super(world);
      this.refreshDimensions(1.0F, 0.75F);
      this.entityCollisionReduction = 0.8F;
      this.isImmuneToFire = true;
   }

   public EntityIllusionDrone(LivingEntity owner, LivingEntity target, DamageProfile profile) {
      this(owner.level);
      this.setOwner(owner.getUUID().toString());
      this.targetContainer.set(target);
      this.damageProfile = profile;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(15.0);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(16, "");
      this.entityData.addObject(17, (byte)0);
   }

   public String func_152113_b() {
      return this.entityData.getWatchableObjectString(16);
   }

   public LivingEntity getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return this.ownerEntity = uuid == null ? null : this.level.getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setOwner(String owner) {
      this.entityData.updateObject(16, owner);
   }

   public boolean isTargetless() {
      return (this.entityData.getWatchableObjectByte(17) & 1) == 1;
   }

   public void setTargetless(boolean flag) {
      this.entityData.updateObject(17, (byte)(this.entityData.getWatchableObjectByte(17) & -2 | (flag ? 1 : 0)));
   }

   public boolean isShooting() {
      return (this.entityData.getWatchableObjectByte(17) & 2) == 2;
   }

   public void setShooting(boolean flag) {
      this.entityData.updateObject(17, (byte)(this.entityData.getWatchableObjectByte(17) & -3 | (flag ? 2 : 0)));
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.targetContainer.readFromNBT(nbt.getCompound("Target"));
      if (nbt.contains("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (s.length() > 0) {
            this.setOwner(s);
         }
      }

      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.put("Target", this.targetContainer.save(new CompoundTag()));
      if (this.func_152113_b() != null) {
         nbt.putString("OwnerUUID", this.func_152113_b());
      }

      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   protected String getHurtSound() {
      return null;
   }

   protected String getDeathSound() {
      return null;
   }

   protected boolean isAIEnabled() {
      return true;
   }

   public void aiStep() {
      this.prevShootingTimer = this.shootingTimer;
      if (this.isTargetless()) {
         if (++this.cloakTimer > 10) {
            this.discard();
         }
      } else {
         if (this.cloakTimer > 0) {
            this.cloakTimer--;
         }

         if (this.shootTimer > 0) {
            this.shootTimer--;
         } else if (this.shootCooldown > 0) {
            this.shootCooldown--;
         }

         LivingEntity target = (LivingEntity)this.targetContainer.get();
         if (!this.level.isClientSide) {
            if (target == null || !target.isAlive()) {
               this.setTargetless(true);
               this.setShooting(false);
               return;
            }

            double dist = 144.0;
            if (this.shootCooldown == 0
               && this.isAlive()
               && !this.isShooting()
               && !target.isInvisible()
               && this.canEntityBeSeen(target)
               && this.distanceToSqr(target) < dist) {
               this.shootCooldown = 10 + this.random.nextInt(30);
               this.shootTimer = 40;
               this.setShooting(true);
            }

            if (this.shootTimer == 0 || !this.isAlive() || target.isInvisible() || !this.canEntityBeSeen(target) || this.distanceToSqr(target) > dist) {
               this.setShooting(false);
            }

            int x = Mth.floor(this.getX());
            int y = Mth.floor(this.getY());
            int z = Mth.floor(this.getZ());
            Block block = Blocks.air;
            double d = 0.0;

            while (y > 0) {
               if ((block = this.level.getBlockState(x, --y, z)) != Blocks.air) {
                  break;
               }
            }

            d = y + block.getBlockBoundsMaxY();
            if (!target.isInvisible()) {
               if (this.getY() < target.getY()) {
                  this.getDeltaMovement().y += 0.05;
               } else if (this.getY() - target.getY() > 2.0 && this.getY() > d + 2.0) {
                  this.getDeltaMovement().y -= 0.03;
               }
            }

            if (this.getY() < d + 2.0) {
               this.getDeltaMovement().y += 0.01;
            } else {
               this.getDeltaMovement().y -= 0.01;
            }

            if (this.isShooting() && this.tickCount % 3 == 0) {
               MovingObjectPosition mop = Raytrace.rayTrace(this, 64.0, 0, 1.0F);
               if (mop != null && mop.entityHit != null && !(mop.entityHit instanceof EntityIllusionDrone) && mop.entityHit.hurtResistantTime < 15) {
                  mop.entityHit.hurtResistantTime = 0;
                  if (!this.damageProfile.apply(mop.entityHit, this.getOwner(), ModDamageSources.causeBulletDamage(this, this.getOwner()), false)) {
                     SFXBulletImpact.executeEntity(this.level, mop.hitVec, mop.hitVec.subtract(Vectors.centerOf(this)).normalize());
                     this.level
                        .playSound(this, SHSounds.SUIT_BULLET_DEFLECT.toString(), 1.0F, 1.1F - this.level.random.nextFloat() * 0.3F);
                  }
               }

               this.playSound(SHSounds.MOB_ILLUSIONDRONE_SHOOT.toString(), 4.0F, 1.0F / (this.getRNG().nextFloat() * 0.3F + 0.7F));
            }
         }

         super.aiStep();
         if (target != null && !target.isInvisible()) {
            double d = 4.0;
            double d0 = target.getX() - target.getDeltaMovement().x * d - this.getX();
            double d1 = target.getBoundingBox().minY - target.getDeltaMovement().y * d + target.height / 2.0F - this.getY() - this.getEyeHeight();
            double d2 = target.getZ() - target.getDeltaMovement().z * d - this.getZ();
            double d3 = Mth.sqrt(d0 * d0 + d2 * d2);
            float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            this.xRot = Mth.wrapDegrees(f1);
            this.renderYawOffset = this.yRot = Mth.wrapDegrees(f);
            if (this.isCollidedHorizontally) {
               this.getDeltaMovement().y += 0.1;
            }

            if (this.getDistanceToEntity(target) > 6.0F) {
               this.moveEntityWithHeading(0.0F, 2.0F);
            }
         }
      }
   }

   public void readSpawnData(ByteBuf buf) {
      this.targetContainer.readSpawnData(buf);
   }

   public void writeSpawnData(ByteBuf buf) {
      this.targetContainer.writeSpawnData(buf);
   }
}
