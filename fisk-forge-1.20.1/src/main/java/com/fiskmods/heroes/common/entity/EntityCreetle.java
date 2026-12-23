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
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EnumCreatureAttribute;
import net.minecraft.world.level.entity.IEntityLivingData;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.monster.EntityMob;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EnumDifficulty;
import net.minecraft.world.level.level.Level;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityCreetle extends Monster {
   public float flightTimer;
   public float prevFlightTimer;
   private boolean prevFlying;

   public EntityCreetle(Level world) {
      super(world);
      this.renderDistanceWeight = 2.0;
      this.setSize(1);
      this.getNavigator().setAvoidsWater(true);
      this.getNavigator().setAvoidSun(true);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(16.0);
      this.getEntityAttribute(Attributes.movementSpeed).setBaseValue(2.0);
      this.getEntityAttribute(Attributes.attackDamage).setBaseValue(2.0);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(12, (byte)0);
      this.dataWatcher.addObject(13, (byte)1);
   }

   public void setSize(int size) {
      this.dataWatcher.updateObject(13, (byte)size);
      this.setSize(0.7F * size, 0.3F * size);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(16 + Math.max((size - 1) * 34, 0));
      this.getEntityAttribute(Attributes.attackDamage).setBaseValue(2 * size);
      this.setHealth(this.getMaxHealth());
      this.experienceValue = 10 * size;
   }

   public float getRenderSizeModifier() {
      return this.getSize();
   }

   public int getSize() {
      return this.dataWatcher.getWatchableObjectByte(13);
   }

   public boolean isFlying() {
      return (this.dataWatcher.getWatchableObjectByte(12) & 1) == 1;
   }

   public void setFlying(boolean flying) {
      byte b = this.dataWatcher.getWatchableObjectByte(12);
      this.dataWatcher.updateObject(12, (byte)(flying ? b | 1 : b & -2));
   }

   public boolean isAngry() {
      return (this.dataWatcher.getWatchableObjectByte(12) & 2) == 2;
   }

   public void setAngry(boolean angry) {
      byte b = this.dataWatcher.getWatchableObjectByte(12);
      this.dataWatcher.updateObject(12, (byte)(angry ? b | 2 : b & -3));
   }

   public int isBosnian() {
      return (this.dataWatcher.getWatchableObjectByte(12) & 4) >> 2;
   }

   public void setBosnian(boolean bosnian) {
      byte b = this.dataWatcher.getWatchableObjectByte(12);
      this.dataWatcher.updateObject(12, (byte)(bosnian ? b | 4 : b & -5));
   }

   protected boolean canTriggerWalking() {
      return true;
   }

   protected Entity findPlayerToAttack() {
      return this.worldObj.getClosestVulnerablePlayerToEntity(this, Math.min(8 * this.getSize(), 64));
   }

   protected boolean canDespawn() {
      return this.worldObj.isDaytime() && !this.isFlying() && !this.isAngry();
   }

   protected void despawnEntity() {
      Result result = null;
      if (this.isNoDespawnRequired()) {
         this.entityAge = 0;
      } else if ((this.entityAge & 31) != 31 || (result = ForgeEventFactory.canEntityDespawn(this)) == Result.DEFAULT) {
         Player player = this.worldObj.getClosestPlayerToEntity(this, -1.0);
         if (player != null) {
            double dx = player.posX - this.posX;
            double dy = player.posY - this.posY;
            double dz = player.posZ - this.posZ;
            double distSq = dx * dx + dy * dy + dz * dz;
            double d = 128.0;
            if (distSq > d * d) {
               this.setDead();
               return;
            }

            d = 32.0;
            if (this.entityAge > 600 && this.rand.nextInt(80) == 0 && distSq > d * d && this.canDespawn()) {
               this.worldObj
                  .playAuxSFX(2001, (int)this.posX, (int)this.posY, (int)this.posZ, Block.getIdFromBlock(Blocks.gravel));
               this.worldObj.playAuxSFX(2006, (int)this.posX, (int)this.posY - 1, (int)this.posZ, 10);
               this.setDead();
            } else if (distSq < d * d) {
               this.entityAge = 0;
            }
         }
      } else if (result == Result.DENY) {
         this.entityAge = 0;
      } else {
         this.setDead();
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

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      }

      if (source == DamageSource.inWall) {
         return false;
      }

      if (super.attackEntityFrom(source, amount)) {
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
               + Math.round((this.rand.nextFloat() - this.worldObj.difficultySetting.getDifficultyId() * 0.2F) * 10.0F);
         }
      } else if (this.attackTime <= 0
         && dist < (this.isFlying() ? 2.0F : 1.2F)
         && entity.boundingBox.maxY > this.boundingBox.minY
         && entity.boundingBox.minY < this.boundingBox.maxY) {
         this.attackTime = 10;
         this.attackEntityAsMob(entity);
      }
   }

   public void attackEntityWithGun() {
      if (!this.worldObj.isRemote) {
         Bullet type = new Bullet();
         ProjectileBehavior behavior = new ProjectileBehaviorBullet(Rule.DMGMULT_DESERTEAGLE, type);
         float range = Rule.RANGE_DESERTEAGLE.get() * type.getRange();
         float spread = Rule.SPREAD_DESERTEAGLE.get() / type.getAccuracy();
         float speed = 25.0F * type.getSpeed();
         ProjectileRay ray = ProjectileRay.castFrom(this, range, speed, 0.0, spread).setTrailLength(2);
         ProjectileSimulator.get(this.worldObj).add(ray, behavior, ProjectileRenderType.BULLET_GUN, new byte[]{1});
         float r = Rule.RECOIL_DESERTEAGLE.get();
         float f = type.getPropellant().getRecoil();
         SFXGunShoot.execute(this.worldObj, this, SplitShort.RIGHT, r * (1.0F + 0.5F * (f - 1.0F)));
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
         if (this.rand.nextFloat() < 0.35F + looting * 0.3F) {
            this.dropItem(item, 1);
         }
      }
   }

   protected void addRandomArmor() {
      if (this.getSize() == 1 && this.rand.nextFloat() < (this.worldObj.difficultySetting == EnumDifficulty.HARD ? 0.01F : 0.002F)) {
         this.setCurrentItemOrArmor(0, new ItemStack(ModItems.desertEagle));
      }
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData entity) {
      if (this.rand.nextFloat() < 0.005F) {
         this.setBosnian(true);
      }

      this.addRandomArmor();
      return super.onSpawnWithEgg(entity);
   }

   public boolean hasGun() {
      return this.getHeldItem() != null && this.getHeldItem().getItem() == ModItems.desertEagle;
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      if (this.isFlying()) {
         nbt.setBoolean("Flying", true);
      }

      if (this.isBosnian() > 0) {
         nbt.setBoolean("Bosnian", true);
      }

      nbt.setByte("Size", (byte)this.getSize());
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      if (nbt.getBoolean("Flying")) {
         this.setFlying(true);
      }

      if (nbt.getBoolean("Bosnian")) {
         this.setBosnian(true);
      }

      if (nbt.hasKey("Size", 99)) {
         this.setSize(nbt.getByte("Size"));
      }
   }

   public void onUpdate() {
      this.renderYawOffset = this.rotationYaw;
      super.onUpdate();
      this.prevRenderYawOffset = this.renderYawOffset;
      this.prevFlightTimer = this.flightTimer;
      if (!this.worldObj.isRemote) {
         if (!this.dead && this.getHeldItem() == null && this.getSize() == 1) {
            for (ItemEntity entity : this.worldObj.getEntitiesWithinAABB(ItemEntity.class, this.boundingBox.expand(1.0, 0.0, 1.0))) {
               if (!entity.isDead) {
                  ItemStack stack = entity.getEntityItem();
                  if (stack != null && stack.getItem() == ModItems.desertEagle) {
                     this.setCurrentItemOrArmor(0, stack);
                     this.equipmentDropChances[0] = 2.0F;
                     this.enablePersistence();
                     this.onItemPickup(entity, 1);
                     entity.setDead();
                  }
               }
            }
         }

         if (this.entityToAttack != null != this.isAngry()) {
            this.setAngry(this.entityToAttack != null);
            if (this.entityToAttack != null) {
               float f = Math.max(24 * this.getSize(), 96);
               AABB aabb = this.boundingBox.expand(f, f, f);

               for (EntityCreetle e : this.worldObj.getEntitiesWithinAABB(EntityCreetle.class, aabb)) {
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
         if (this.isEntityAlive()) {
            if (this.fallDistance > 1.0F) {
               shouldFly = true;
            } else if (this.entityToAttack == null
               || !(this.entityToAttack.posY > this.posY + 2.0)
                  && this.hasPath()
                  && this.canEntityBeSeen(this.entityToAttack)
                  && !this.hasGun()) {
               if (this.isFlying() && !this.onGround) {
                  shouldFly = true;
               }
            } else {
               shouldFly = true;
            }
         }

         if (this.isFlying()) {
            if (!shouldFly) {
               this.setFlying(false);
            } else if (this.entityToAttack != null) {
               double d = 4.0;
               double d0 = this.entityToAttack.posX - this.entityToAttack.motionX * d - this.posX;
               double d1 = this.entityToAttack.boundingBox.minY
                  - this.entityToAttack.motionY * d
                  + this.entityToAttack.height / 2.0F
                  - this.posY
                  - this.getEyeHeight();
               double d2 = this.entityToAttack.posZ - this.entityToAttack.motionZ * d - this.posZ;
               double d3 = Mth.sqrt_double(d0 * d0 + d2 * d2);
               float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
               float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
               this.rotationPitch = Mth.wrapAngleTo180_float(f1);
               this.renderYawOffset = this.rotationYaw = Mth.wrapAngleTo180_float(f);
               if (this.isCollidedHorizontally) {
                  this.motionY += 0.1;
               }

               this.moveEntityWithHeading(0.0F, 2.0F);
            }
         } else if (shouldFly) {
            this.setFlying(true);
         }
      } else if (!this.prevFlying && this.isFlying()) {
         FiskHeroes.proxy.playSound(this, "creetle_fly", 1.5F, 1.0F, this.isBosnian());
         this.prevFlying = true;
      }

      if (this.prevFlying = this.isFlying()) {
         if (this.flightTimer < 1.0F) {
            this.flightTimer += 0.125F;
         }
      } else if (this.flightTimer > 0.0F) {
         this.flightTimer -= 0.125F;
      }

      this.flightTimer = Mth.clamp_float(this.flightTimer, 0.0F, 1.0F);
      if (this.worldObj.isRemote) {
         int size = this.getSize();
         this.setSize(0.7F * size, 0.3F * size);
         this.setPosition(this.posX, this.posY, this.posZ);
      }
   }

   protected void updateEntityActionState() {
      super.updateEntityActionState();
      if (this.isFlying()) {
         this.fallDistance = 0.0F;
         if (!this.worldObj.isRemote) {
            if (this.entityToAttack != null) {
               double d = this.entityToAttack.boundingBox.minY + this.entityToAttack.height * 0.75 + this.rand.nextDouble() - 0.5;
               d += this.rand.nextGaussian() * Math.min(this.getDistanceToEntity(this.entityToAttack), 10.0F);
               double d1 = Math.min(Math.abs(this.posY - d), 2.0) / 2.0 * 0.04;
               if (this.posY < d) {
                  this.motionY += d1;
               } else {
                  this.motionY -= d1;
               }
            } else if (!this.onGround) {
               this.motionY -= 0.006;
            }
         }
      }
   }

   public boolean getCanSpawnHere() {
      return Mth.floor_double(this.boundingBox.minY) >= 63 && super.getCanSpawnHere();
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   protected void fall(float distance) {
      if (!this.isFlying()) {
         super.fall(distance);
      }
   }

   protected void updateFallState(double distance, boolean onGround) {
      if (!this.isFlying()) {
         super.updateFallState(distance, onGround);
      }
   }

   public void moveEntityWithHeading(float strafe, float forward) {
      if (!this.isFlying()) {
         super.moveEntityWithHeading(strafe, forward);
      } else {
         if (this.isInWater()) {
            this.moveFlying(strafe, forward, 0.02F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.8;
            this.motionY *= 0.8;
            this.motionZ *= 0.8;
         } else if (this.handleLavaMovement()) {
            this.moveFlying(strafe, forward, 0.02F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.5;
            this.motionY *= 0.5;
            this.motionZ *= 0.5;
         } else {
            float f = 0.91F;
            if (this.onGround) {
               f = this.worldObj
                     .getBlock(
                        Mth.floor_double(this.posX),
                        Mth.floor_double(this.boundingBox.minY) - 1,
                        Mth.floor_double(this.posZ)
                     )
                     .slipperiness
                  * 0.91F;
            }

            float f1 = 0.16277136F / (f * f * f);
            this.moveFlying(strafe, forward, this.onGround ? 0.1F * f1 : 0.04F);
            f = 0.91F;
            if (this.onGround) {
               f = this.worldObj
                     .getBlock(
                        Mth.floor_double(this.posX),
                        Mth.floor_double(this.boundingBox.minY) - 1,
                        Mth.floor_double(this.posZ)
                     )
                     .slipperiness
                  * 0.91F;
            }

            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= f;
            this.motionY *= f;
            this.motionZ *= f;
         }

         this.prevLimbSwingAmount = this.limbSwingAmount;
         double dx = this.posX - this.prevPosX;
         double dz = this.posZ - this.prevPosZ;
         float f = Mth.sqrt_double(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         this.limbSwingAmount = this.limbSwingAmount + (f - this.limbSwingAmount) * 0.4F;
         this.limbSwing = this.limbSwing + this.limbSwingAmount;
      }
   }

   public boolean isOnLadder() {
      return !this.isFlying() && super.isOnLadder();
   }
}
