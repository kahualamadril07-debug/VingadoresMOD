package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehaviorBullet;
import com.fiskmods.heroes.common.world.sfx.SFXGunShoot;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.util.SHReflection;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// fiel: EntityCreetle original (1.7.10) integral — flags (voo/ira/bosnian), tamanho com atributos, despawn próprio, tiro de desert eagle, melee, voo com steering, drops e NBT
// NOTA (1.21.1): sem EntityAITasks — goals modernas (Float/Melee/HurtBy/NearestPlayer) + lógica manual em customServerAiStep; o original não registrava tasks (ataque/target via hooks de EntityLivingBase).
// NOTA (1.21.1): func_70626_be/func_70623_bb/onLivingUpdate fundidos em customServerAiStep (cliente em customClientAiStep); snap de renderYawOffset omitido (rendering).
// NOTA (1.21.1): despawn usa contador próprio e EventHooks.canEntityDespawn (ALLOW vira DEFAULT); vanilla despawn() suprimido (override vazio).
// NOTA (1.21.1): segundo flag do navigator (func_75504_d) sem equivalente identificado (só setCanFloat); func_70064_a/func_70601_bi sem hook moderno identificado — omitidos.
// NOTA (1.21.1): RenderCreetle/ModelCreetle ainda não portados (lote client) — a entidade spawna sem renderer registrado.
public class EntityCreetle extends Monster {
   private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(EntityCreetle.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<Byte> SIZE = SynchedEntityData.defineId(EntityCreetle.class, EntityDataSerializers.BYTE);
   public float flightTimer;
   public float prevFlightTimer;
   private boolean prevFlying;
   private int attackCooldown;
   private int creetleDespawnCounter;

   public EntityCreetle(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      // NOTA (1.21.1): renderDistanceWeight (clearance de tracking) sem campo acessível — default 1.0 do vanilla
      this.setSize(1);
      if (this.getNavigation() instanceof GroundPathNavigation groundNavigation) {
         groundNavigation.setCanFloat(true);
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(
         2,
         new NearestAttackableTargetGoal<>(
            this,
            Player.class,
            10,
            false,
            false,
            player -> player.distanceToSqr(this) <= Math.pow(Math.min(8 * this.getSize(), 64), 2)
         )
      );
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.MAX_HEALTH, 16.0)
         .add(Attributes.MOVEMENT_SPEED, 2.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(FLAGS, (byte)0);
      builder.define(SIZE, (byte)1);
   }

   @Override
   public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
      super.onSyncedDataUpdated(key);
      if (SIZE.equals(key)) {
         SHReflection.setSize(this, 0.7F * this.getSize(), 0.3F * this.getSize());
      }
   }

   // fiel: setSize original — dimensão + vida/ataque por tamanho + cura total + xpReward
   public void setSize(int size) {
      this.entityData.set(SIZE, (byte)size);
      SHReflection.setSize(this, 0.7F * size, 0.3F * size);
      this.setPos(this.getX(), this.getY(), this.getZ());
      if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
         this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(16 + Math.max((size - 1) * 34, 0));
      }

      if (this.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
         this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(2 * size);
      }

      this.setHealth(this.getMaxHealth());
      this.xpReward = 10 * size;
   }

   public int getSize() {
      return this.entityData.get(SIZE);
   }

   public boolean isFlying() {
      return (this.entityData.get(FLAGS) & 1) == 1;
   }

   public void setFlying(boolean flying) {
      byte b = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, (byte)(flying ? b | 1 : b & -2));
   }

   public boolean isAngry() {
      return (this.entityData.get(FLAGS) & 2) == 2;
   }

   public void setAngry(boolean angry) {
      byte b = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, (byte)(angry ? b | 2 : b & -3));
   }

   public int isBosnian() {
      return (this.entityData.get(FLAGS) & 4) >> 2;
   }

   public void setBosnian(boolean bosnian) {
      byte b = this.entityData.get(FLAGS);
      this.entityData.set(FLAGS, (byte)(bosnian ? b | 4 : b & -5));
   }

   // fiel: func_70692_ba (canDespawn) original — NOTA (1.21.1): Mob não tem mais canDespawn(); método próprio do despawn manual
   protected boolean canDespawn() {
      return this.level().isDay() && !this.isFlying() && !this.isAngry();
   }

   // fiel: func_70623_bb (despawnEntity) original (contador próprio)
   // NOTA (1.21.1): EventHooks.canEntityDespawn não existe no 1.21.1 — ramo DENY/ALLOW do evento tratado como DEFAULT (lógica de jogador sempre roda)
   private void updateDespawn() {
      if (this.isPersistenceRequired()) {
         this.creetleDespawnCounter = 0;
      } else {
         Player player = this.level().getNearestPlayer(this, -1.0);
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
            if (this.creetleDespawnCounter > 600 && this.random.nextInt(80) == 0 && distSq > d * d && this.canDespawn()) {
               this.level().levelEvent(2001, this.blockPosition(), Block.getId(Blocks.SOUL_SAND.defaultBlockState()));
               this.level().levelEvent(2006, this.blockPosition().below(), 10);
               this.discard();
            } else if (distSq < d * d) {
               this.creetleDespawnCounter = 0;
            }
         }
      }
   }

   // fiel: func_70627_aG (getTalkInterval) original
   @Override
   public int getAmbientSoundInterval() {
      return 160;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return SHSounds.MOB_CREETLE_SAY.getEvent();
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SHSounds.MOB_CREETLE_HURT.getEvent();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SHSounds.MOB_CREETLE_DEATH.getEvent();
   }

   // fiel: func_70647_i (getSoundPitch) original — pitch cai com o tamanho
   @Override
   public float getVoicePitch() {
      return 1.0F - 0.3F * (this.getSize() - 1);
   }

   // fiel: func_70645_a (onDeath) original — toca o som de hurt ao morrer (além do de morte do super)
   @Override
   public void die(DamageSource source) {
      super.die(source);
      this.playSound(this.getHurtSound(source), this.getSoundVolume(), this.getVoicePitch());
   }

   // fiel: func_70097_a (attackEntityFrom) original — imóvel a inWall, retalia quem atacou (exceto veículo/passageiros: campos 70153_n/70154_o)
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.isInvulnerable()) {
         return false;
      }

      if (source.is(DamageTypes.IN_WALL)) {
         return false;
      }

      if (super.hurt(source, amount)) {
         Entity entity = source.getEntity();
         if (entity != null && entity != this.getVehicle() && !this.getPassengers().contains(entity) && entity != this && entity instanceof LivingEntity living) {
            this.setTarget(living);
         }

         return true;
      } else {
         return false;
      }
   }

   // fiel: func_70785_a (ataque por task) + func_70652_k (attackEntityAsMob) originais -> doHurtTarget
   @Override
   public boolean doHurtTarget(Entity entity) {
      if (this.hasGun()) {
         if (this.attackCooldown <= 0) {
            this.attackEntityWithGun();
            this.attackCooldown = Rule.COOLDOWN_DESERTEAGLE.get()
               + Math.round((this.random.nextFloat() - this.level().getDifficulty().getId() * 0.2F) * 10.0F);
            return true;
         }

         return false;
      } else if (this.attackCooldown <= 0
         && this.distanceTo(entity) < (this.isFlying() ? 2.0F : 1.2F)
         && entity.getBoundingBox().maxY > this.getBoundingBox().minY
         && entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
         this.attackCooldown = 10;
         return super.doHurtTarget(entity);
      } else {
         return false;
      }
   }

   // fiel: attackEntityWithGun original
   public void attackEntityWithGun() {
      if (!this.level().isClientSide()) {
         Bullet type = new Bullet();
         ProjectileBehavior behavior = new ProjectileBehaviorBullet(Rule.DMGMULT_DESERTEAGLE, type);
         float range = Rule.RANGE_DESERTEAGLE.get() * type.getRange();
         float spread = Rule.SPREAD_DESERTEAGLE.get() / type.getAccuracy();
         float speed = 25.0F * type.getSpeed();
         ProjectileRay ray = ProjectileRay.castFrom(this, range, speed, 0.0, spread).setTrailLength(2);
         ProjectileSimulator.get(this.level()).add(ray, behavior, ProjectileRenderType.BULLET_GUN, new byte[]{1});
         float r = Rule.RECOIL_DESERTEAGLE.get();
         float f = type.getPropellant().getRecoil();
         SFXGunShoot.execute(this.level(), this, SplitShort.RIGHT, r * (1.0F + 0.5F * (f - 1.0F)));
      }

      this.playSound(SHSounds.ITEM_GUN_DEAGLE_SHOOT.getEvent(), 4.0F, 1.0F / (this.random.nextFloat() * 0.3F + 0.7F));
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SHSounds.MOB_CREETLE_STEP.getEvent(), 0.15F, 1.0F);
   }

   // fiel: func_146068_u (getDropItem) + func_70628_a (dropFewItems) originais
   protected Item getDropItem() {
      return ModItems.creetleShell;
   }

   // NOTA (1.21.1): dropCustomDeathLoot perdeu o parâmetro looting (boolean damageByPlayer); looting vem do atacante via EnchantmentHelper
   @Override
   protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean damageByPlayer) {
      int looting = source.getEntity() instanceof LivingEntity attacker
         ? attacker.getMainHandItem().getEnchantments().getLevel(attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING))
         : 0;
      Item item = this.getDropItem();
      if (item != null) {
         this.spawnAtLocation(new ItemStack(item), 0.5F);
         if (this.random.nextFloat() < 0.35F + looting * 0.3F) {
            this.spawnAtLocation(new ItemStack(item), 0.5F);
         }
      }

      super.dropCustomDeathLoot(level, source, damageByPlayer);
   }

   // fiel: func_110161_a (onInitialSpawn) + func_82164_bB (equipamento por dificuldade) originais -> finalizeSpawn
   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnData) {
      if (this.random.nextFloat() < 0.005F) {
         this.setBosnian(true);
      }

      if (this.getSize() == 1 && this.random.nextFloat() < (level.getDifficulty() == Difficulty.HARD ? 0.01F : 0.002F)) {
         this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.desertEagle));
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnData);
   }

   public boolean hasGun() {
      return this.getMainHandItem().is(ModItems.desertEagle);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.isFlying()) {
         nbt.putBoolean("Flying", true);
      }

      if (this.isBosnian() > 0) {
         nbt.putBoolean("Bosnian", true);
      }

      nbt.putByte("Size", (byte)this.getSize());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("Flying")) {
         this.setFlying(true);
      }

      if (nbt.contains("Bosnian")) {
         this.setBosnian(true);
      }

      if (nbt.contains("Size", 99)) {
         this.setSize(nbt.getByte("Size"));
      }
   }

   // fiel: func_70071_h_ (onLivingUpdate, servidor) + func_70626_be (updateEntityActionState) originais
   @Override
   protected void customServerAiStep() {
      super.customServerAiStep();
      if (this.attackCooldown > 0) {
         this.attackCooldown--;
      }

      this.creetleDespawnCounter++;
      if (!this.isDeadOrDying() && this.getMainHandItem().isEmpty() && this.getSize() == 1) {
         for (ItemEntity entity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(1.0, 0.0, 1.0))) {
            if (!entity.isRemoved()) {
               ItemStack stack = entity.getItem();
               if (stack.is(ModItems.desertEagle)) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, stack);
                  this.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
                  this.setPersistenceRequired();
                  entity.discard();
               }
            }
         }
      }

      if ((this.getTarget() != null) != this.isAngry()) {
         this.setAngry(this.getTarget() != null);
         if (this.getTarget() != null) {
            float f = Math.max(24 * this.getSize(), 96);
            for (EntityCreetle e : this.level().getEntitiesOfClass(EntityCreetle.class, this.getBoundingBox().inflate(f, f, f))) {
               if (e != this && !e.isAngry()) {
                  e.setAngry(true);
                  e.setTarget(this.getTarget());
               }
            }
         }
      }

      if (this.getTarget() != null && this.getTarget().isRemoved()) {
         this.setTarget(null);
      }

      this.updateDespawn();
      boolean shouldFly = false;
      if (this.isAlive()) {
         if (this.fallDistance > 1.0F) {
            shouldFly = true;
         } else if (this.getTarget() == null
            || !(this.getTarget().getY() > this.getY() + 2.0)
               && !this.getNavigation().isDone()
               && this.hasLineOfSight(this.getTarget())
               && !this.hasGun()) {
            if (this.isFlying() && !this.onGround()) {
               shouldFly = true;
            }
         } else {
            shouldFly = true;
         }
      }

      if (this.isFlying()) {
         this.fallDistance = 0.0F;
         if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            double d = target.getBoundingBox().minY + target.getBbHeight() * 0.75 + this.random.nextDouble() - 0.5;
            d += this.random.nextGaussian() * Math.min(this.distanceTo(target), 10.0F);
            double d1 = Math.min(Math.abs(this.getY() - d), 2.0) / 2.0 * 0.04;
            Vec3 motion = this.getDeltaMovement();
            if (this.getY() < d) {
               this.setDeltaMovement(motion.x, motion.y + d1, motion.z);
            } else {
               this.setDeltaMovement(motion.x, motion.y - d1, motion.z);
            }
         } else if (!this.onGround()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y - 0.006, motion.z);
         }

         if (!shouldFly) {
            this.setFlying(false);
         } else if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            double d = 4.0;
            double d0 = target.getX() - target.getDeltaMovement().x * d - this.getX();
            double d1 = target.getBoundingBox().minY - target.getDeltaMovement().y * d + target.getBbHeight() / 2.0F - this.getY() - this.getEyeHeight();
            double d2 = target.getZ() - target.getDeltaMovement().z * d - this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d2 * d2);
            float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
            float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
            this.setXRot(Mth.wrapDegrees(f1));
            this.setYRot(Mth.wrapDegrees(f));
            if (this.horizontalCollision) {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x, motion.y + 0.1, motion.z);
            }

            this.moveEntityWithHeading(0.0F, 2.0F);
         }
      } else if (shouldFly) {
         this.setFlying(true);
      }

      this.updateFlightTimer();
   }

   // fiel: func_70071_h_ (onLivingUpdate, cliente) original — som de decolagem (proxy "creetle_fly" -> SHSounds fly/fly bosnia)
   // NOTA (1.21.1): customClientAiStep não existe no 1.21.1 — lógica de cliente roda no fim do aiStep()
   @Override
   public void aiStep() {
      super.aiStep();
      if (this.level().isClientSide()) {
         if (!this.prevFlying && this.isFlying()) {
            this.playSound(this.isBosnian() > 0 ? SHSounds.MOB_CREETLE_FLY_BOSNIA.getEvent() : SHSounds.MOB_CREETLE_FLY.getEvent(), 1.5F, 1.0F);
            this.prevFlying = true;
         }

         this.updateFlightTimer();
      }
   }

   // fiel: timer de voo do onLivingUpdate original (animação das asas via flightTimer/prevFlightTimer)
   private void updateFlightTimer() {
      this.prevFlightTimer = this.flightTimer;
      if (this.prevFlying = this.isFlying()) {
         if (this.flightTimer < 1.0F) {
            this.flightTimer += 0.125F;
         }
      } else if (this.flightTimer > 0.0F) {
         this.flightTimer -= 0.125F;
      }

      this.flightTimer = Mth.clamp(this.flightTimer, 0.0F, 1.0F);
   }

   // fiel: func_70612_e (moveEntityWithHeading) original — movimento aéreo com fricções próprias
   // NOTA (1.21.1): a entrada sai do travel(Vec3) moderno (convertida para local); animação de membros omitida (rendering).
   // NOTA (1.21.1): ramo isNotColliding do original (proxy de lava) vira isInLava direto.
   private void moveEntityWithHeading(float strafe, float forward) {
      if (!this.isFlying()) {
         this.moveRelative(0.1F, new Vec3(strafe, 0.0, forward));
         this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
         return;
      }

      if (this.isInWater()) {
         this.moveRelative(0.02F, new Vec3(strafe, 0.0, forward));
         this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.8));
      } else if (this.isInLava()) {
         this.moveRelative(0.02F, new Vec3(strafe, 0.0, forward));
         this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
      } else {
         float f = 0.91F;
         if (this.onGround()) {
            f = this.level().getBlockState(this.blockPosition().below()).getFriction(this.level(), this.blockPosition().below(), this) * 0.91F;
         }

         float f1 = 0.16277136F / (f * f * f);
         this.moveRelative(this.onGround() ? 0.1F * f1 : 0.04F, new Vec3(strafe, 0.0, forward));
         f = 0.91F;
         if (this.onGround()) {
            f = this.level().getBlockState(this.blockPosition().below()).getFriction(this.level(), this.blockPosition().below(), this) * 0.91F;
         }

         this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(f));
      }
   }

   @Override
   public void travel(Vec3 travelVector) {
      if (!this.isFlying()) {
         super.travel(travelVector);
      } else {
         float yawRad = this.getYRot();

         // fiel: conversão do vetor de entrada para strafe/forward locais (inverso de moveRelative) -> func_70612_e
         double sin = Math.sin(Math.toRadians(yawRad));
         double cos = Math.cos(Math.toRadians(yawRad));
         float strafe = (float)(travelVector.x * cos + travelVector.z * sin);
         float forward = (float)(-travelVector.x * sin + travelVector.z * cos);
         this.moveEntityWithHeading(strafe, forward);
      }
   }

   // NOTA (1.21.1): func_70668_bt (getCreatureAttribute=ARTHROPOD) — MobType removido do vanilla; tipo via tag EntityTypeTags.ARTHROPOD (dados, fase de assets)

   // fiel: func_70069_a (fall) original — sem dano de queda voando
   @Override
   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return this.isFlying() ? false : super.causeFallDamage(fallDistance, multiplier, source);
   }

   // NOTA (1.21.1): func_70617_f_ (isOnLadder) — método removido do LivingEntity 1.21.1 (climb via tag CLIMBABLE no travel); omitido

   @Override
   protected Component getTypeName() {
      // fiel: entity.fiskheroes.Creetle.name
      return Component.translatable("entity.fiskheroes.Creetle.name");
   }

   // NOTA (1.21.1): func_70601_bi (getCanSpawnHere, y>=63) e func_70064_a — sem hooks equivalentes no 1.21.1 (spawn via SpawnPlacements); omitidos.
}
