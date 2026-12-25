package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Item;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class EntityCactus extends AbstractGolem implements IEntitySelector, INonBreathing {
   public int idlingTick;

   public EntityCactus(Level world) {
      super(world);
      this.getNavigation().setCanSwim(true);
      this.tasks.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
      this.tasks.addGoal(2, new MoveTowardsTargetGoal(this, 0.9, 32.0F));
      this.tasks.addGoal(4, new MoveTowardsRestrictionGoal(this, 1.0));
      this.tasks.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
      this.tasks.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.tasks.addGoal(8, new IdleLookGoal(this));
      this.targetTasks.addGoal(2, new HurtByTargetGoal(this, false));
      this.targetTasks.addGoal(3, new NearestAttackableTargetGoal(this, LivingEntity.class, 0, false, true, this));
      this.setCactusSize(1 + this.random.nextInt(3));
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(16, 0);
      this.entityData.addObject(17, (byte)0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35);
      this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
   }

   public boolean isEntityApplicable(Entity entity) {
      if (!(entity instanceof LivingEntity)) {
         return false;
      } else if (entity instanceof EntityCactus || entity.isInvulnerableTo()) {
         return false;
      } else if (entity instanceof Player && ((Player)entity).getAbilities.instabuild) {
         return false;
      } else {
         return Modifier.CACTUS_RECRUITMENT.test((LivingEntity)entity)
            ? false
            : entity instanceof Enemy || !(entity instanceof Animal) && !(entity instanceof AbstractGolem);
      }
   }

   public boolean isAIEnabled() {
      return true;
   }

   protected int decreaseAirSupply(int air) {
      return air;
   }

   protected void collideWithEntity(Entity entity) {
      if (entity instanceof LivingEntity && this.isEntityApplicable(entity) && this.random.nextInt(20) == 0) {
         this.setTarget((LivingEntity)entity);
      }

      super.collideWithEntity(entity);
   }

   public AABB getCollisionBox(Entity entity) {
      return entity.getBoundingBox();
   }

   public AABB getBoundingBox() {
      return this.getBoundingBox();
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

   public void aiStep() {
      super.aiStep();
      this.refreshDimensions(1.0F, this.getCactusSize());
      if (!this.level.isClientSide) {
         if (this.isWet() && this.getHealth() < this.getMaxHealth() && this.tickCount % Rule.TICKS_CACTUSHEALRATE.get() == 0) {
            this.heal(1.0F);
         }

         for (LivingEntity entity : this.level.selectEntitiesWithinAABB(LivingEntity.class, this.getBoundingBox().expand(0.3, 0.3, 0.3), this)) {
            entity.hurt(ModDamageSources.SPIKE.apply(this), this.getAttackStrength());
         }

         if (this.getEntityToAttack() == null) {
            if (++this.idlingTick > Rule.TICKS_CACTUSLIFESPAN.get() && !this.level.isClientSide) {
               int x = Mth.floor(this.getX());
               int y = Mth.floor(this.getY());
               int z = Mth.floor(this.getZ());
               if (Blocks.cactus.canBlockStay(this.level, x, y, z)) {
                  for (int i = 0; i < this.getCactusSize(); i++) {
                     this.level.setBlock(x, y + i, z, Blocks.cactus);
                  }

                  this.discard();
               } else {
                  this.setHealth(0.0F);
               }
            }
         } else {
            this.idlingTick = 0;
         }
      }

      if (this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z > 2.5E-7 && this.random.nextInt(5) == 0) {
         int i = Mth.floor(this.getX());
         int j = Mth.floor(this.getY() - 0.2 - this.yOffset);
         int k = Mth.floor(this.getZ());
         Block block = this.level.getBlockState(i, j, k);
         if (block.defaultBlockState() != Material.air) {
            this.level
               .spawnParticle(
                  "blockcrack_" + Block.getIdFromBlock(block) + "_" + this.level.getBlockMetadata(i, j, k),
                  this.getX() + (this.random.nextFloat() - 0.5) * this.width,
                  this.getBoundingBox().minY + 0.1,
                  this.getZ() + (this.random.nextFloat() - 0.5) * this.width,
                  4.0 * (this.random.nextFloat() - 0.5),
                  0.5,
                  (this.random.nextFloat() - 0.5) * 4.0
               );
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag nbttagcompound) {
      super.addAdditionalSaveData(nbttagcompound);
      nbttagcompound.putInt("Size", this.getCactusSize());
      nbttagcompound.putBoolean("Donator", this.isDonatorSummoned());
      nbttagcompound.putInt("Idle", this.idlingTick);
   }

   public void readAdditionalSaveData(CompoundTag nbttagcompound) {
      super.readAdditionalSaveData(nbttagcompound);
      this.setCactusSize(nbttagcompound.getInt("Size"));
      this.setDonatorSummoned(nbttagcompound.getBoolean("Donator"));
      this.idlingTick = nbttagcompound.getInt("Idle");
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

   public void discard() {
      int i = this.getCactusSize();
      if (!this.level.isClientSide && i > 1 && this.getHealth() <= 0.0F) {
         for (int j = 0; j < Math.min(i, 3); j++) {
            float f = j % 2 - 0.5F;
            float f1 = j / 2 - 0.5F;
            EntityCactus entity = new EntityCactus(this.level);
            entity.setCactusSize(1);
            entity.setDonatorSummoned(this.isDonatorSummoned());
            entity.moveTo(this.getX() + f, this.getY() + 0.5, this.getZ() + f1, this.random.nextFloat() * 360.0F, 0.0F);
            this.level.addFreshEntity(entity);
         }
      }

      super.discard();
   }

   public boolean getCanSpawnHere() {
      return false;
   }

   public int getCactusSize() {
      return this.entityData.getWatchableObjectInt(16);
   }

   public void setCactusSize(int size) {
      this.entityData.updateObject(16, size);
      this.refreshDimensions(1.0F, size);
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.min(size, 3) * 5);
      this.setHealth(this.getMaxHealth());
      this.experienceValue = Math.min(size, 3);
   }

   public boolean isDonatorSummoned() {
      return this.entityData.getWatchableObjectByte(17) != 0;
   }

   public void setDonatorSummoned(boolean flag) {
      this.entityData.updateObject(17, (byte)(flag ? 1 : 0));
   }
}
