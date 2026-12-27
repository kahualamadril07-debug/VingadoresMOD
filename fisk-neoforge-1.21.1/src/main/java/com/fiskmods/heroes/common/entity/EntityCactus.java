package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHReflection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// fiel: EntityCactus original (1.7.10) integral — golem-cacto que espalha dano de espinhos no contato, se cura parado no chão, envelhece virando blocos de cacto (ou morre se o solo não sustenta) e se divide em mini-cactos ao morrer
// NOTA (1.21.1): EntityGolem vira AbstractGolem; goals modernos (MoveTowardsTarget/MoveTowardsRestriction sem equivalente vanilla — MeleeAttackGoal cobre a aproximação); o loop func_82167_n vira push(); caixas de colisão delegadas (func_70114_g/func_70046_E), isNonBoss (func_70104_M) e getMaxAir identidade (func_70682_h) omitidos; setDead (divisão) via die()+checagem no tick com guarda; poeira blockcrack vira BlockParticleOption; dimensões no cliente dependem do pacote de spawn (F7); ATTACK_DAMAGE registrado no supplier e ajustado por setCactusSize.
public class EntityCactus extends AbstractGolem implements INonBreathing {
   private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(EntityCactus.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Byte> DONATOR = SynchedEntityData.defineId(EntityCactus.class, EntityDataSerializers.BYTE);

   public int idlingTick;
   private boolean splitDone;

   public EntityCactus(Level level) {
      this(SHEntities.CACTUS.get(), level);
   }

   public EntityCactus(EntityType<? extends AbstractGolem> type, Level level) {
      super(type, level);
      if (this.getNavigation() instanceof GroundPathNavigation groundNavigation) {
         groundNavigation.setCanFloat(true);
      }

      this.setCactusSize(1 + this.random.nextInt(3));
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, false, true, this::isApplicable));
   }

   // fiel: func_110147_ax (applyEntityAttributes) original — via evento (SHEntityAttributes)
   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.35)
         .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SIZE, 1);
      builder.define(DONATOR, (byte)0);
   }

   @Override
   protected net.minecraft.network.chat.Component getTypeName() {
      // fiel: entity.fiskheroes.Cactus.name
      return net.minecraft.network.chat.Component.translatable("entity.fiskheroes.Cactus.name");
   }

   // fiel: func_82704_a (isApplicable) original — seletor de alvo (IEntitySelector)
   public boolean isApplicable(LivingEntity entity) {
      if (entity instanceof EntityCactus || entity.isBaby()) {
         return false;
      } else if (entity instanceof Player player && player.isCreative()) {
         return false;
      } else {
         return Modifier.CACTUS_RECRUITMENT.test(entity)
            ? false
            : entity instanceof Enemy || (!(entity instanceof Animal) && !(entity instanceof AbstractGolem));
      }
   }

   // fiel: func_70636_d (onLivingUpdate) original
   @Override
   public void tick() {
      super.tick();
      SHReflection.setSize(this, 1.0F, this.getCactusSize());
      if (!this.level().isClientSide()) {
         if (this.onGround() && this.getHealth() < this.getMaxHealth() && this.tickCount % Rule.TICKS_CACTUSHEALRATE.get() == 0) {
            this.heal(1.0F);
         }

         for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.3, 0.3, 0.3), this::isApplicable)) {
            entity.hurt(ModDamageSources.SPIKE.apply(this), this.getAttackStrength());
         }

         if (this.getTarget() == null) {
            if (++this.idlingTick > Rule.TICKS_CACTUSLIFESPAN.get()) {
               int x = Mth.floor(this.getX());
               int y = Mth.floor(this.getY());
               int z = Mth.floor(this.getZ());
               BlockPos pos = new BlockPos(x, y, z);
               if (Blocks.CACTUS.canSurvive(Blocks.CACTUS.defaultBlockState(), this.level(), pos)) {
                  for (int i = 0; i < this.getCactusSize(); i++) {
                     this.level().setBlock(new BlockPos(x, y + i, z), Blocks.CACTUS.defaultBlockState(), 3);
                  }

                  this.discard();
               } else {
                  this.setHealth(0.0F);
               }
            }
         } else {
            this.idlingTick = 0;
         }

         if (this.getHealth() <= 0.0F) {
            this.splitCacti();
         }
      }

      double dx = this.getDeltaMovement().x;
      double dz = this.getDeltaMovement().z;
      if (dx * dx + dz * dz > 2.5E-7 && this.random.nextInt(5) == 0) {
         int i = Mth.floor(this.getX());
         int j = Mth.floor(this.getY() - 0.2 - this.getEyeHeight());
         int k = Mth.floor(this.getZ());
         BlockState blockState = this.level().getBlockState(new BlockPos(i, j, k));
         if (!blockState.isAir()) {
            this.level().addParticle(
               new BlockParticleOption(ParticleTypes.BLOCK, blockState),
               this.getX() + (this.random.nextFloat() - 0.5F) * this.getBbWidth(),
               this.getBoundingBox().minY + 0.1,
               this.getZ() + (this.random.nextFloat() - 0.5F) * this.getBbWidth(),
               4.0 * (this.random.nextFloat() - 0.5),
               0.5,
               (this.random.nextFloat() - 0.5) * 4.0
            );
         }
      }
   }

   protected float getAttackStrength() {
      return Math.min(this.getCactusSize(), 3) * 2;
   }

   // fiel: func_70106_y (setDead) original — divisão em mini-cactos ao morrer (via die() e checagem no tick, sem repetir)
   @Override
   public void die(DamageSource source) {
      this.splitCacti();
      super.die(source);
   }

   private void splitCacti() {
      if (this.splitDone) {
         return;
      }

      this.splitDone = true;
      int i = this.getCactusSize();
      if (!this.level().isClientSide() && i > 1 && this.getHealth() <= 0.0F) {
         for (int j = 0; j < Math.min(i, 3); j++) {
            float f = j % 2 - 0.5F;
            float f1 = j / 2 - 0.5F;
            EntityCactus entity = new EntityCactus(SHEntities.CACTUS.get(), this.level());
            entity.setCactusSize(1);
            entity.setDonatorSummoned(this.isDonatorSummoned());
            entity.moveTo(this.getX() + f, this.getY() + 0.5, this.getZ() + f1, this.random.nextFloat() * 360.0F, 0.0F);
            this.level().addFreshEntity(entity);
         }
      }
   }

   // fiel: func_82167_n (collideWithEntity) original adaptado — ataque corpo a corpo raro no contato
   @Override
   public void push(Entity entity) {
      if (entity instanceof LivingEntity living && this.isApplicable(living) && this.random.nextInt(20) == 0) {
         this.doHurtTarget(living);
      }

      super.push(entity);
   }

   // fiel: func_70067_L (canBeCollidedWith) original — retornava !isDead
   @Override
   public boolean canBeCollidedWith() {
      return !this.isRemoved();
   }

   // fiel: func_70601_bi (getCanSpawnHere) original — nunca surge naturalmente
   @Override
   public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnReason) {
      return false;
   }

   // fiel: func_70639_aQ/func_70621_aR/func_70673_aS (sons) originais — todos nulos
   @Override
   public SoundEvent getAmbientSound() {
      return null;
   }

   @Override
   public SoundEvent getHurtSound(DamageSource source) {
      return null;
   }

   @Override
   public SoundEvent getDeathSound() {
      return null;
   }

   // fiel: func_145780_a (playStepSound) original
   @Override
   protected void playStepSound(BlockPos pos, BlockState block) {
      this.playSound(SHSounds.MOB_CACTUS_STEP.getEvent(), 1.0F, 1.0F);
   }

   // fiel: func_70628_a (dropFewItems) original
   @Override
   protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
      if (this.getCactusSize() == 1) {
         this.spawnAtLocation(new ItemStack(Items.CACTUS, 1));
      } else if (this.getCactusSize() > 3) {
         this.spawnAtLocation(new ItemStack(Items.CACTUS, this.getCactusSize() - 3));
      }

      super.dropCustomDeathLoot(level, source, recentlyHit);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Size", this.getCactusSize());
      nbt.putBoolean("Donator", this.isDonatorSummoned());
      nbt.putInt("Idle", this.idlingTick);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setCactusSize(nbt.getInt("Size"));
      this.setDonatorSummoned(nbt.getBoolean("Donator"));
      this.idlingTick = nbt.getInt("Idle");
   }

   public int getCactusSize() {
      return this.entityData.get(SIZE);
   }

   public void setCactusSize(int size) {
      this.entityData.set(SIZE, size);
      SHReflection.setSize(this, 1.0F, size);
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.min(size, 3) * 5);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Math.min(size, 3) * 2);
      this.setHealth(this.getMaxHealth());
      this.xpReward = Math.min(size, 3);
   }

   public boolean isDonatorSummoned() {
      return this.entityData.get(DONATOR) != 0;
   }

   public void setDonatorSummoned(boolean flag) {
      this.entityData.set(DONATOR, (byte)(flag ? 1 : 0));
   }
}
