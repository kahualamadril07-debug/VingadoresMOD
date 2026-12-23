package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.commands.IEntitySelector;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.world.level.entity.ai.EntityAIHurtByTarget;
import net.minecraft.world.level.entity.ai.EntityAILookIdle;
import net.minecraft.world.level.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.world.level.entity.ai.EntityAIMoveTowardsTarget;
import net.minecraft.world.level.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.world.level.entity.ai.EntityAIWander;
import net.minecraft.world.level.entity.ai.EntityAIWatchClosest;
import net.minecraft.world.level.entity.monster.EntityGolem;
import net.minecraft.world.level.entity.monster.IMob;
import net.minecraft.world.level.entity.animal.EntityAnimal;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class EntityCactus extends AbstractGolem implements IEntitySelector, INonBreathing {
   public int idlingTick;

   public EntityCactus(Level world) {
      super(world);
      this.getNavigator().setCanSwim(true);
      this.tasks.addTask(1, new EntityAIAttackOnCollide(this, 1.0, true));
      this.tasks.addTask(2, new EntityAIMoveTowardsTarget(this, 0.9, 32.0F));
      this.tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 1.0));
      this.tasks.addTask(6, new EntityAIWander(this, 0.6));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, Player.class, 6.0F));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.targetTasks.addTask(2, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, LivingEntity.class, 0, false, true, this));
      this.setCactusSize(1 + this.rand.nextInt(3));
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(17, (byte)0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(Attributes.movementSpeed).setBaseValue(0.35);
      this.getEntityAttribute(Attributes.knockbackResistance).setBaseValue(1.0);
   }

   public boolean isEntityApplicable(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      } else if (entity instanceof EntityCactus || entity.isEntityInvulnerable()) {
         return false;
      } else if (entity instanceof Player && ((Player)entity).capabilities.isCreativeMode) {
         return false;
      } else {
         return Modifier.CACTUS_RECRUITMENT.test((LivingEntity)entity)
            ? false
            : entity instanceof IMob || !(entity instanceof Animal) && !(entity instanceof AbstractGolem);
      }
   }

   public boolean isAIEnabled() {
      return true;
   }

   protected int decreaseAirSupply(int air) {
      return air;
   }

   protected void collideWithEntity(Entity entity) {
      if (entity instanceof LivingEntity && this.isEntityApplicable(entity) && this.rand.nextInt(20) == 0) {
         this.setAttackTarget((LivingEntity)entity);
      }

      super.collideWithEntity(entity);
   }

   public AABB getCollisionBox(Entity entity) {
      return entity.boundingBox;
   }

   public AABB getBoundingBox() {
      return this.boundingBox;
   }

   public boolean canBePushed() {
      return true;
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   protected float getAttackStrength() {
      return Math.min(this.getCactusSize(), 3) * 2;
   }

   public void onLivingUpdate() {
      super.onLivingUpdate();
      this.setSize(1.0F, this.getCactusSize());
      if (!this.worldObj.isRemote) {
         if (this.isWet() && this.getHealth() < this.getMaxHealth() && this.ticksExisted % Rule.TICKS_CACTUSHEALRATE.get() == 0) {
            this.heal(1.0F);
         }

         for (LivingEntity entity : this.worldObj.selectEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().expand(0.3, 0.3, 0.3), this)) {
            entity.attackEntityFrom(ModDamageSources.SPIKE.apply(this), this.getAttackStrength());
         }

         if (this.getEntityToAttack() == null) {
            if (++this.idlingTick > Rule.TICKS_CACTUSLIFESPAN.get() && !this.worldObj.isRemote) {
               int x = Mth.floor_double(this.posX);
               int y = Mth.floor_double(this.posY);
               int z = Mth.floor_double(this.posZ);
               if (Blocks.cactus.canBlockStay(this.worldObj, x, y, z)) {
                  for (int i = 0; i < this.getCactusSize(); i++) {
                     this.worldObj.setBlock(x, y + i, z, Blocks.cactus);
                  }

                  this.setDead();
               } else {
                  this.setHealth(0.0F);
               }
            }
         } else {
            this.idlingTick = 0;
         }
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > 2.5E-7 && this.rand.nextInt(5) == 0) {
         int i = Mth.floor_double(this.posX);
         int j = Mth.floor_double(this.posY - 0.2 - this.yOffset);
         int k = Mth.floor_double(this.posZ);
         Block block = this.worldObj.getBlock(i, j, k);
         if (block.getMaterial() != Material.air) {
            this.worldObj
               .spawnParticle(
                  "blockcrack_" + Block.getIdFromBlock(block) + "_" + this.worldObj.getBlockMetadata(i, j, k),
                  this.posX + (this.rand.nextFloat() - 0.5) * this.width,
                  this.boundingBox.minY + 0.1,
                  this.posZ + (this.rand.nextFloat() - 0.5) * this.width,
                  4.0 * (this.rand.nextFloat() - 0.5),
                  0.5,
                  (this.rand.nextFloat() - 0.5) * 4.0
               );
         }
      }
   }

   public void writeEntityToNBT(CompoundTag nbttagcompound) {
      super.writeEntityToNBT(nbttagcompound);
      nbttagcompound.setInteger("Size", this.getCactusSize());
      nbttagcompound.setBoolean("Donator", this.isDonatorSummoned());
      nbttagcompound.setInteger("Idle", this.idlingTick);
   }

   public void readEntityFromNBT(CompoundTag nbttagcompound) {
      super.readEntityFromNBT(nbttagcompound);
      this.setCactusSize(nbttagcompound.getInteger("Size"));
      this.setDonatorSummoned(nbttagcompound.getBoolean("Donator"));
      this.idlingTick = nbttagcompound.getInteger("Idle");
   }

   protected String getLivingSound() {
      return null;
   }

   protected String getHurtSound() {
      return null;
   }

   protected String getDeathSound() {
      return null;
   }

   protected void playStepSound(int x, int y, int z, Block block) {
      this.playSound(SHSounds.MOB_CACTUS_STEP.toString(), 1.0F, 1.0F);
   }

   protected void dropFewItems(boolean recentlyHit, int looting) {
      if (this.getCactusSize() == 1) {
         this.dropItem(Item.getItemFromBlock(Blocks.cactus), this.getCactusSize());
      } else if (this.getCactusSize() > 3) {
         this.dropItem(Item.getItemFromBlock(Blocks.cactus), this.getCactusSize() - 3);
      }
   }

   public void setDead() {
      int i = this.getCactusSize();
      if (!this.worldObj.isRemote && i > 1 && this.getHealth() <= 0.0F) {
         for (int j = 0; j < Math.min(i, 3); j++) {
            float f = j % 2 - 0.5F;
            float f1 = j / 2 - 0.5F;
            EntityCactus entity = new EntityCactus(this.worldObj);
            entity.setCactusSize(1);
            entity.setDonatorSummoned(this.isDonatorSummoned());
            entity.setLocationAndAngles(this.posX + f, this.posY + 0.5, this.posZ + f1, this.rand.nextFloat() * 360.0F, 0.0F);
            this.worldObj.spawnEntityInWorld(entity);
         }
      }

      super.setDead();
   }

   public boolean getCanSpawnHere() {
      return false;
   }

   public int getCactusSize() {
      return this.dataWatcher.getWatchableObjectInt(16);
   }

   public void setCactusSize(int size) {
      this.dataWatcher.updateObject(16, size);
      this.setSize(1.0F, size);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(Math.min(size, 3) * 5);
      this.setHealth(this.getMaxHealth());
      this.experienceValue = Math.min(size, 3);
   }

   public boolean isDonatorSummoned() {
      return this.dataWatcher.getWatchableObjectByte(17) != 0;
   }

   public void setDonatorSummoned(boolean flag) {
      this.dataWatcher.updateObject(17, (byte)(flag ? 1 : 0));
   }
}
