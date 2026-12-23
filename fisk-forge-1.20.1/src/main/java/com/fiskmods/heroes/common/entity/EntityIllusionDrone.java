package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.world.sfx.SFXBulletImpact;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.EntityFlying;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.IEntityOwnable;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.monster.IMob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityIllusionDrone extends FlyingMob implements IMob, IEntityOwnable, IEntityAdditionalSpawnData, INonBreathing {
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
      this.setSize(1.0F, 0.75F);
      this.entityCollisionReduction = 0.8F;
      this.isImmuneToFire = true;
   }

   public EntityIllusionDrone(LivingEntity owner, LivingEntity target, DamageProfile profile) {
      this(owner.worldObj);
      this.setOwner(owner.getUniqueID().toString());
      this.targetContainer.set(target);
      this.damageProfile = profile;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(15.0);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, "");
      this.dataWatcher.addObject(17, (byte)0);
   }

   public String func_152113_b() {
      return this.dataWatcher.getWatchableObjectString(16);
   }

   public LivingEntity getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return this.ownerEntity = uuid == null ? null : this.worldObj.getPlayerEntityByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setOwner(String owner) {
      this.dataWatcher.updateObject(16, owner);
   }

   public boolean isTargetless() {
      return (this.dataWatcher.getWatchableObjectByte(17) & 1) == 1;
   }

   public void setTargetless(boolean flag) {
      this.dataWatcher.updateObject(17, (byte)(this.dataWatcher.getWatchableObjectByte(17) & -2 | (flag ? 1 : 0)));
   }

   public boolean isShooting() {
      return (this.dataWatcher.getWatchableObjectByte(17) & 2) == 2;
   }

   public void setShooting(boolean flag) {
      this.dataWatcher.updateObject(17, (byte)(this.dataWatcher.getWatchableObjectByte(17) & -3 | (flag ? 2 : 0)));
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.targetContainer.readFromNBT(nbt.getCompoundTag("Target"));
      if (nbt.hasKey("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (s.length() > 0) {
            this.setOwner(s);
         }
      }

      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setTag("Target", this.targetContainer.writeToNBT(new CompoundTag()));
      if (this.func_152113_b() != null) {
         nbt.setString("OwnerUUID", this.func_152113_b());
      }

      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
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

   public void onLivingUpdate() {
      this.prevShootingTimer = this.shootingTimer;
      if (this.isTargetless()) {
         if (++this.cloakTimer > 10) {
            this.setDead();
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
         if (!this.worldObj.isRemote) {
            if (target == null || !target.isEntityAlive()) {
               this.setTargetless(true);
               this.setShooting(false);
               return;
            }

            double dist = 144.0;
            if (this.shootCooldown == 0
               && this.isEntityAlive()
               && !this.isShooting()
               && !target.isInvisible()
               && this.canEntityBeSeen(target)
               && this.getDistanceSqToEntity(target) < dist) {
               this.shootCooldown = 10 + this.rand.nextInt(30);
               this.shootTimer = 40;
               this.setShooting(true);
            }

            if (this.shootTimer == 0 || !this.isEntityAlive() || target.isInvisible() || !this.canEntityBeSeen(target) || this.getDistanceSqToEntity(target) > dist) {
               this.setShooting(false);
            }

            int x = Mth.floor_double(this.posX);
            int y = Mth.floor_double(this.posY);
            int z = Mth.floor_double(this.posZ);
            Block block = Blocks.air;
            double d = 0.0;

            while (y > 0) {
               if ((block = this.worldObj.getBlock(x, --y, z)) != Blocks.air) {
                  break;
               }
            }

            d = y + block.getBlockBoundsMaxY();
            if (!target.isInvisible()) {
               if (this.posY < target.posY) {
                  this.motionY += 0.05;
               } else if (this.posY - target.posY > 2.0 && this.posY > d + 2.0) {
                  this.motionY -= 0.03;
               }
            }

            if (this.posY < d + 2.0) {
               this.motionY += 0.01;
            } else {
               this.motionY -= 0.01;
            }

            if (this.isShooting() && this.ticksExisted % 3 == 0) {
               MovingObjectPosition mop = Raytrace.rayTrace(this, 64.0, 0, 1.0F);
               if (mop != null && mop.entityHit != null && !(mop.entityHit instanceof EntityIllusionDrone) && mop.entityHit.hurtResistantTime < 15) {
                  mop.entityHit.hurtResistantTime = 0;
                  if (!this.damageProfile.apply(mop.entityHit, this.getOwner(), ModDamageSources.causeBulletDamage(this, this.getOwner()), false)) {
                     SFXBulletImpact.executeEntity(this.worldObj, mop.hitVec, mop.hitVec.subtract(Vectors.centerOf(this)).normalize());
                     this.worldObj
                        .playSoundAtEntity(this, SHSounds.SUIT_BULLET_DEFLECT.toString(), 1.0F, 1.1F - this.worldObj.rand.nextFloat() * 0.3F);
                  }
               }

               this.playSound(SHSounds.MOB_ILLUSIONDRONE_SHOOT.toString(), 4.0F, 1.0F / (this.getRNG().nextFloat() * 0.3F + 0.7F));
            }
         }

         super.onLivingUpdate();
         if (target != null && !target.isInvisible()) {
            double d = 4.0;
            double d0 = target.posX - target.motionX * d - this.posX;
            double d1 = target.boundingBox.minY - target.motionY * d + target.height / 2.0F - this.posY - this.getEyeHeight();
            double d2 = target.posZ - target.motionZ * d - this.posZ;
            double d3 = Mth.sqrt_double(d0 * d0 + d2 * d2);
            float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            this.rotationPitch = Mth.wrapAngleTo180_float(f1);
            this.renderYawOffset = this.rotationYaw = Mth.wrapAngleTo180_float(f);
            if (this.isCollidedHorizontally) {
               this.motionY += 0.1;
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
