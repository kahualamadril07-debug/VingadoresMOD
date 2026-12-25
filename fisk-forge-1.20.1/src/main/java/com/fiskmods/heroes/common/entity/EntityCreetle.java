package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehaviorBullet;
import com.fiskmods.heroes.common.world.sfx.SFXGunShoot;
import com.fiskmods.heroes.common.compat.Event.Result;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobType;
import com.fiskmods.heroes.common.compat.IEntityLivingData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.event.ForgeEventFactory;

public class EntityCreetle extends Monster {
   public float flightTimer;
   public float prevFlightTimer;
   private boolean prevFlying;

   public EntityCreetle(Level world) {
      super(world);
      this.renderDistanceWeight = 2.0;
      this.refreshDimensions(1);
      this.getNavigation().setAvoidsWater(true);
      this.getNavigation().setAvoidSun(true);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16.0);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(2.0);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2.0);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(12, (byte)0);
      this.entityData.addObject(13, (byte)1);
   }

   public void refreshDimensions(int size) {
      this.entityData.updateObject(13, (byte)size);
      this.refreshDimensions(0.7F * size, 0.3F * size);
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16 + Math.max((size - 1) * 34, 0));
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2 * size);
      this.setHealth(this.getMaxHealth());
      this.experienceValue = 10 * size;
   }

   public float getRenderSizeModifier() {
      return this.getSize();
   }

   public int getSize() {
      return this.entityData.getWatchableObjectByte(13);
   }

   public boolean flying() {
      return (this.entityData.getWatchableObjectByte(12) & 1) == 1;
   }

   public void setFlying(boolean flying) {
      byte b = this.entityData.getWatchableObjectByte(12);
      this.entityData.updateObject(12, (byte)(flying ? b | 1 : b & -2));
   }

   public boolean isAngry() {
      return (this.entityData.getWatchableObjectByte(12) & 2) == 2;
   }

   public void setAngry(boolean angry) {
      byte b = this.entityData.getWatchableObjectByte(12);
      this.entityData.updateObject(12, (byte)(angry ? b | 2 : b & -3));
   }

   public int isBosnian() {
      return (this.entityData.getWatchableObjectByte(12) & 4) >> 2;
   }

   public void setBosnian(boolean bosnian) {
      byte b = this.entityData.getWatchableObjectByte(12);
      this.entityData.updateObject(12, (byte)(bosnian ? b | 4 : b & -5));
   }

   protected boolean canTriggerWalking() {
      return true;
   }

   protected Entity findPlayerToAttack() {
      return this.level.getClosestVulnerablePlayerToEntity(this, Math.min(8 * this.getSize(), 64));
   }

   protected boolean canDespawn() {
      return this.level.isDay() && !this.flying() && !this.isAngry();
   }

   protected void despawnEntity() {
      Result result = null;
      if (this.isNoDespawnRequired()) {
         this.entityAge = 0;
      } else if ((this.entityAge & 31) != 31 || (result = ForgeEventFactory.canEntityDespawn(this)) == Result.DEFAULT) {
         Player player = this.level.getNearestPlayer(this, -1.0);
         if (player != null) {
            double dx = player.getX() - this.getX();
            double dy = player.getY() - this.getY();
            double dz = player.getZ() - this.getZ();
            double distSq = dx * dx + dy * dy + dz * dz;
            double d = 128.0;
            if (distSq > d * d) {
               this.discard();
               return;
            }

            d = 32.0;
            if (this.entityAge > 600 && this.random.nextInt(80) == 0 && distSq > d * d && this.canDespawn()) {
               this.level
                  .levelEvent(2001, (int)this.getX(), (int)this.getY(), (int)this.getZ(), Block.getIdFromBlock(Blocks.gravel));
               this.level.levelEvent(2006, (int)this.getX(), (int)this.getY() - 1, (int)this.getZ(), 10);
               this.discard();
            } else if (distSq < d * d) {
               this.entityAge = 0;
            }
         }
      } else if (result == Result.DENY) {
         this.entityAge = 0;
      } else {
         this.discard();
      }
   }

   public int getTalkInterval() {
      return 160;
   }

   protected String getLivingSound() {
      return SHSounds.MOB_CREETLE_SAY.toString();
   }

   protected String getHurtSound() {
      return SHSounds.MOB_CREETLE_HURT.toString();
   }

   protected String getDeathSound() {
      return SHSounds.MOB_CREETLE_DEATH.toString();
   }

   public float getSoundPitch() {
      return 1.0F - 0.3F * (this.getSize() - 1);
   }

   public void onDeath(DamageSource source) {
      super.onDeath(source);
      this.playSound(this.getHurtSound(), this.getSoundVolume(), this.getSoundPitch());
   }

   public boolean hurt(DamageSource source, float amount) {
      if (this.isInvulnerableTo()) {
         return false;
      }

      if (source == DamageSource.inWall) {
         return false;
      }

      if (super.hurt(source, amount)) {
         Entity entity = source.getEntity();
         if (this.riddenByEntity != entity && this.ridingEntity != entity) {
            if (entity != this) {
               this.entityToAttack = entity;
            }

            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   protected void attackEntity(Entity entity, float dist) {
      if (this.hasGun()) {
         if (this.attackTime <= 0) {
            this.attackEntityWithGun();
            this.attackTime = Rule.COOLDOWN_DESERTEAGLE.get()
               + Math.round((this.random.nextFloat() - this.level.difficultySetting.getDifficultyId() * 0.2F) * 10.0F);
         }
      } else if (this.attackTime <= 0
         && dist < (this.flying() ? 2.0F : 1.2F)
         && entity.getBoundingBox().maxY > this.getBoundingBox().minY
         && entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
         this.attackTime = 10;
         this.attackEntityAsMob(entity);
      }
   }

   public void attackEntityWithGun() {
      if (!this.level.isClientSide) {
         Bullet type = new Bullet();
         ProjectileBehavior behavior = new ProjectileBehaviorBullet(Rule.DMGMULT_DESERTEAGLE, type);
         float range = Rule.RANGE_DESERTEAGLE.get() * type.getRange();
         float spread = Rule.SPREAD_DESERTEAGLE.get() / type.getAccuracy();
         float speed = 25.0F * type.getSpeed();
         ProjectileRay ray = ProjectileRay.castFrom(this, range, speed, 0.0, spread).setTrailLength(2);
         ProjectileSimulator.get(this.level).add(ray, behavior, ProjectileRenderType.BULLET_GUN, new byte[]{1});
         float r = Rule.RECOIL_DESERTEAGLE.get();
         float f = type.getPropellant().getRecoil();
         SFXGunShoot.execute(this.level, this, SplitShort.RIGHT, r * (1.0F + 0.5F * (f - 1.0F)));
      }

      this.playSound(SHSounds.ITEM_GUN_DEAGLE_SHOOT.toString(), 4.0F, 1.0F / (this.getRNG().nextFloat() * 0.3F + 0.7F));
   }

   public void playStepSound(int x, int y, int z, Block block) {
      this.playSound(SHSounds.MOB_CREETLE_STEP.toString(), 0.15F, 1.0F);
   }

   protected Item getDropItem() {
      return ModItems.creetleShell;
   }

   protected void dropFewItems(boolean hitByPlayer, int looting) {
      Item item = this.getDropItem();
      if (item != null) {
         this.dropItem(item, 1);
         if (this.random.nextFloat() < 0.35F + looting * 0.3F) {
            this.dropItem(item, 1);
         }
      }
   }

   protected void addRandomArmor() {
      if (this.getSize() == 1 && this.random.nextFloat() < (this.level.difficultySetting == EnumDifficulty.HARD ? 0.01F : 0.002F)) {
         this.setItemSlot(0, new ItemStack(ModItems.desertEagle));
      }
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData entity) {
      if (this.random.nextFloat() < 0.005F) {
         this.setBosnian(true);
      }

      this.addRandomArmor();
      return super.finalizeSpawn(entity);
   }

   public boolean hasGun() {
      return this.getMainHandItem() != null && this.getMainHandItem().getItem() == ModItems.desertEagle;
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.flying()) {
         nbt.putBoolean("Flying", true);
      }

      if (this.isBosnian() > 0) {
         nbt.putBoolean("Bosnian", true);
      }

      nbt.putByte("Size", (byte)this.getSize());
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.getBoolean("Flying")) {
         this.setFlying(true);
      }

      if (nbt.getBoolean("Bosnian")) {
         this.setBosnian(true);
      }

      if (nbt.contains("Size", 99)) {
         this.refreshDimensions(nbt.getByte("Size"));
      }
   }

   public void onUpdate() {
      this.renderYawOffset = this.yRot;
      super.onUpdate();
      this.prevRenderYawOffset = this.renderYawOffset;
      this.prevFlightTimer = this.flightTimer;
      if (!this.level.isClientSide) {
         if (!this.dead && this.getMainHandItem() == null && this.getSize() == 1) {
            for (ItemEntity entity : this.level.getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().expand(1.0, 0.0, 1.0))) {
               if (!entity.isDead) {
                  ItemStack stack = entity.getEntityItem();
                  if (stack != null && stack.getItem() == ModItems.desertEagle) {
                     this.setItemSlot(0, stack);
                     this.equipmentDropChances[0] = 2.0F;
                     this.enablePersistence();
                     this.onItemPickup(entity, 1);
                     entity.discard();
                  }
               }
            }
         }

         if (this.entityToAttack != null != this.isAngry()) {
            this.setAngry(this.entityToAttack != null);
            if (this.entityToAttack != null) {
               float f = Math.max(24 * this.getSize(), 96);
               AABB aabb = this.getBoundingBox().expand(f, f, f);

               for (EntityCreetle e : this.level.getEntitiesOfClass(EntityCreetle.class, aabb)) {
                  if (e != this && !e.isAngry()) {
                     e.setAngry(true);
                     e.entityToAttack = this.entityToAttack;
                  }
               }
            }
         }

         if (this.entityToAttack != null && this.entityToAttack.isDead) {
            this.entityToAttack = null;
         }

         boolean shouldFly = false;
         if (this.isAlive()) {
            if (this.fallDistance > 1.0F) {
               shouldFly = true;
            } else if (this.entityToAttack == null
               || !(this.entityToAttack.getY() > this.getY() + 2.0)
                  && this.hasPath()
                  && this.canEntityBeSeen(this.entityToAttack)
                  && !this.hasGun()) {
               if (this.flying() && !this.onGround) {
                  shouldFly = true;
               }
            } else {
               shouldFly = true;
            }
         }

         if (this.flying()) {
            if (!shouldFly) {
               this.setFlying(false);
            } else if (this.entityToAttack != null) {
               double d = 4.0;
               double d0 = this.entityToAttack.getX() - this.entityToAttack.getDeltaMovement().x * d - this.getX();
               double d1 = this.entityToAttack.getBoundingBox().minY
                  - this.entityToAttack.getDeltaMovement().y * d
                  + this.entityToAttack.height / 2.0F
                  - this.getY()
                  - this.getEyeHeight();
               double d2 = this.entityToAttack.getZ() - this.entityToAttack.getDeltaMovement().z * d - this.getZ();
               double d3 = Mth.sqrt(d0 * d0 + d2 * d2);
               float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
               float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
               this.xRot = Mth.wrapDegrees(f1);
               this.renderYawOffset = this.yRot = Mth.wrapDegrees(f);
               if (this.isCollidedHorizontally) {
                  this.getDeltaMovement().y += 0.1;
               }

               this.moveEntityWithHeading(0.0F, 2.0F);
            }
         } else if (shouldFly) {
            this.setFlying(true);
         }
      } else if (!this.prevFlying && this.flying()) {
         FiskHeroes.proxy.playSound(this, "creetle_fly", 1.5F, 1.0F, this.isBosnian());
         this.prevFlying = true;
      }

      if (this.prevFlying = this.flying()) {
         if (this.flightTimer < 1.0F) {
            this.flightTimer += 0.125F;
         }
      } else if (this.flightTimer > 0.0F) {
         this.flightTimer -= 0.125F;
      }

      this.flightTimer = Mth.clamp(this.flightTimer, 0.0F, 1.0F);
      if (this.level.isClientSide) {
         int size = this.getSize();
         this.refreshDimensions(0.7F * size, 0.3F * size);
         this.setPos(this.getX(), this.getY(), this.getZ());
      }
   }

   protected void updateEntityActionState() {
      super.updateEntityActionState();
      if (this.flying()) {
         this.fallDistance = 0.0F;
         if (!this.level.isClientSide) {
            if (this.entityToAttack != null) {
               double d = this.entityToAttack.getBoundingBox().minY + this.entityToAttack.height * 0.75 + this.random.nextDouble() - 0.5;
               d += this.random.nextGaussian() * Math.min(this.getDistanceToEntity(this.entityToAttack), 10.0F);
               double d1 = Math.min(Math.abs(this.getY() - d), 2.0) / 2.0 * 0.04;
               if (this.getY() < d) {
                  this.getDeltaMovement().y += d1;
               } else {
                  this.getDeltaMovement().y -= d1;
               }
            } else if (!this.onGround) {
               this.getDeltaMovement().y -= 0.006;
            }
         }
      }
   }

   public boolean getCanSpawnHere() {
      return Mth.floor(this.getBoundingBox().minY) >= 63 && super.getCanSpawnHere();
   }

   public MobType getCreatureAttribute() {
      return MobType.ARTHROPOD;
   }

   protected void fall(float distance) {
      if (!this.flying()) {
         super.fall(distance);
      }
   }

   protected void updateFallState(double distance, boolean onGround) {
      if (!this.flying()) {
         super.updateFallState(distance, onGround);
      }
   }

   public void moveEntityWithHeading(float strafe, float forward) {
      if (!this.flying()) {
         super.moveEntityWithHeading(strafe, forward);
      } else {
         if (this.isInWater()) {
            this.moveFlying(strafe, forward, 0.02F);
            this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
            this.getDeltaMovement().x *= 0.8;
            this.getDeltaMovement().y *= 0.8;
            this.getDeltaMovement().z *= 0.8;
         } else if (this.handleLavaMovement()) {
            this.moveFlying(strafe, forward, 0.02F);
            this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
            this.getDeltaMovement().x *= 0.5;
            this.getDeltaMovement().y *= 0.5;
            this.getDeltaMovement().z *= 0.5;
         } else {
            float f = 0.91F;
            if (this.onGround) {
               f = this.level
                     .getBlockState(
                        Mth.floor(this.getX()),
                        Mth.floor(this.getBoundingBox().minY) - 1,
                        Mth.floor(this.getZ())
                     )
                     .slipperiness
                  * 0.91F;
            }

            float f1 = 0.16277136F / (f * f * f);
            this.moveFlying(strafe, forward, this.onGround ? 0.1F * f1 : 0.04F);
            f = 0.91F;
            if (this.onGround) {
               f = this.level
                     .getBlockState(
                        Mth.floor(this.getX()),
                        Mth.floor(this.getBoundingBox().minY) - 1,
                        Mth.floor(this.getZ())
                     )
                     .slipperiness
                  * 0.91F;
            }

            this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
            this.getDeltaMovement().x *= f;
            this.getDeltaMovement().y *= f;
            this.getDeltaMovement().z *= f;
         }

         this.prevLimbSwingAmount = this.limbSwingAmount;
         double dx = this.getX() - this.xo;
         double dz = this.getZ() - this.zo;
         float f = Mth.sqrt(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         this.limbSwingAmount = this.limbSwingAmount + (f - this.limbSwingAmount) * 0.4F;
         this.limbSwing = this.limbSwing + this.limbSwingAmount;
      }
   }

   public boolean isOnLadder() {
      return !this.flying() && super.isOnLadder();
   }
}
