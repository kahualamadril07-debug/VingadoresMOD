package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.world.sfx.SFXBulletImpact;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// fiel: EntityIllusionDrone original (1.7.10) integral — drone voador de ilusão: paira sobre o alvo mantendo distância do chão, mira no alvo previsto e dispara rajadas por raytrace com o damageProfile (deflexão com SFXBulletImpact); sem alvo, se desliga (targetless) e some
// NOTA (1.21.1): EntityFlying vira FlyingMob (sem goals — movimento manual no tick, como o original) e IMob vira Enemy; entityCollisionReduction/isAirBorne sem equivalente (omitidos); o super.tick() roda sempre (no ramo targetless/morte do alvo o original saltava a física — diferença imperceptível com o FlyingMob parado); func_70612_e (moveEntityWithHeading) vira impulso na direção da mira; spawn-data do alvo adiada à F7 (pacote de spawn); altura do solo por collision shape.
public class EntityIllusionDrone extends FlyingMob implements Enemy, INonBreathing {
   private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(EntityIllusionDrone.class, EntityDataSerializers.STRING);
   // fiel: flags do DW 17 (bit 0 = targetless, bit 1 = shooting)
   private static final EntityDataAccessor<Byte> FLAGS = SynchedEntityData.defineId(EntityIllusionDrone.class, EntityDataSerializers.BYTE);

   private final EntityContainer<LivingEntity> targetContainer = new EntityContainer<>(LivingEntity.class, this);
   private DamageProfile damageProfile = DamageProfiles.ILLUSION_DRONE;
   private LivingEntity ownerEntity;
   public int cloakTimer;
   public int shootCooldown;
   public int shootTimer;
   public float shootingTimer;
   public float prevShootingTimer;

   public EntityIllusionDrone(EntityType<? extends FlyingMob> type, Level level) {
      super(type, level);
      SHReflection.setSize(this, 1.0F, 0.75F);
   }

   // fiel: EntityIllusionDrone(EntityLivingBase owner, EntityLivingBase target, DamageProfile profile)
   public EntityIllusionDrone(LivingEntity owner, LivingEntity target, DamageProfile profile) {
      this(SHEntities.ILLUSION_DRONE.get(), owner.level());
      this.setOwner(owner.getUUID().toString());
      this.targetContainer.set(target);
      this.damageProfile = profile;
   }

   // fiel: func_110147_ax (applyEntityAttributes) original — via evento (SHEntityAttributes)
   public static AttributeSupplier.Builder createAttributes() {
      return net.minecraft.world.entity.Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 15.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, "");
      builder.define(FLAGS, (byte)0);
   }

   public LivingEntity getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getOwnerId());
         return this.ownerEntity = this.level().getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public String getOwnerId() {
      return this.entityData.get(OWNER);
   }

   public void setOwner(String owner) {
      this.entityData.set(OWNER, owner);
   }

   public boolean isTargetless() {
      return (this.entityData.get(FLAGS) & 1) == 1;
   }

   public void setTargetless(boolean flag) {
      this.entityData.set(FLAGS, (byte)(this.entityData.get(FLAGS) & -2 | (flag ? 1 : 0)));
   }

   public boolean isShooting() {
      return (this.entityData.get(FLAGS) & 2) == 2;
   }

   public void setShooting(boolean flag) {
      this.entityData.set(FLAGS, (byte)(this.entityData.get(FLAGS) & -3 | (flag ? 2 : 0)));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.targetContainer.readFromNBT(nbt.getCompound("Target"));
      if (nbt.contains("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (!s.isEmpty()) {
            this.setOwner(s);
         }
      }

      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.put("Target", this.targetContainer.writeToNBT(new CompoundTag()));
      nbt.putString("OwnerUUID", this.getOwnerId());
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   // fiel: func_70621_aR/func_70673_aS (sons de dano/morte) originais — nulos
   @Override
   public SoundEvent getHurtSound(DamageSource source) {
      return null;
   }

   @Override
   public SoundEvent getDeathSound() {
      return null;
   }

   // fiel: func_70636_d (onLivingUpdate) original — movimento manual de voo + mira + tiro
   // NOTA (1.21.1): sem goals (o original também não tinha — EntityFlying vazio); super.tick() sempre roda (ver cabeçalho)
   @Override
   public void tick() {
      this.prevShootingTimer = this.shootingTimer;
      LivingEntity target = null;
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

         target = this.targetContainer.get();
         if (!this.level().isClientSide()) {
            if (target == null || !target.isAlive()) {
               this.setTargetless(true);
               this.setShooting(false);
            } else {
               double dist = 144.0;
               if (this.shootCooldown == 0
                  && this.isAlive()
                  && !this.isShooting()
                  && !target.isInvisible()
                  && this.hasLineOfSight(target)
                  && this.distanceToSqr(target) < dist) {
                  this.shootCooldown = 10 + this.random.nextInt(30);
                  this.shootTimer = 40;
                  this.setShooting(true);
               }

               if (this.shootTimer == 0 || !this.isAlive() || target.isInvisible() || !this.hasLineOfSight(target) || this.distanceToSqr(target) > dist) {
                  this.setShooting(false);
               }

               int x = Mth.floor(this.getX());
               int y = Mth.floor(this.getY());
               int z = Mth.floor(this.getZ());
               BlockState blockState = Blocks.AIR.defaultBlockState();

               while (y > 0) {
                  blockState = this.level().getBlockState(new BlockPos(x, --y, z));
                  if (!blockState.isAir()) {
                     break;
                  }
               }

               double d = y + (blockState.isAir() ? 0.0 : blockState.getCollisionShape(this.level(), new BlockPos(x, y, z)).max(net.minecraft.core.Direction.Axis.Y));
               Vec3 motion = this.getDeltaMovement();
               double motionY = motion.y;
               if (!target.isInvisible()) {
                  if (this.getY() < target.getY()) {
                     motionY += 0.05;
                  } else if (this.getY() - target.getY() > 2.0 && this.getY() > d + 2.0) {
                     motionY -= 0.03;
                  }
               }

               if (this.getY() < d + 2.0) {
                  motionY += 0.01;
               } else {
                  motionY -= 0.01;
               }

               this.setDeltaMovement(motion.x, motionY, motion.z);

               if (this.isShooting() && this.tickCount % 3 == 0) {
                  HitResult mop = Raytrace.rayTrace(this, 64.0F, 0, 1.0F);
                  if (mop instanceof EntityHitResult entityHit
                     && !(entityHit.getEntity() instanceof EntityIllusionDrone)
                     && entityHit.getEntity().invulnerableTime < 15) {
                     entityHit.getEntity().invulnerableTime = 0;
                     if (!this.damageProfile.apply(entityHit.getEntity(), this.getOwner(), ModDamageSources.causeBulletDamage(this, this.getOwner()), false)) {
                        Vec3 hitVec = mop.getLocation();
                        SFXBulletImpact.executeEntity(this.level(), hitVec, hitVec.subtract(Vectors.centerOf(this)).normalize());
                        this.playSound(SHSounds.SUIT_BULLET_DEFLECT.getEvent(), 1.0F, 1.1F - this.level().random.nextFloat() * 0.3F);
                     }
                  }

                  this.playSound(SHSounds.MOB_ILLUSIONDRONE_SHOOT.getEvent(), 4.0F, 1.0F / (this.random.nextFloat() * 0.3F + 0.7F));
               }
            }
         }
      }

      super.tick();
      if (target != null && target.isAlive() && !target.isInvisible()) {
         double d = 4.0;
         double d0 = target.getX() - target.getDeltaMovement().x * d - this.getX();
         double d1 = target.getBoundingBox().minY - target.getDeltaMovement().y * d + target.getBbHeight() / 2.0F - this.getY() - this.getEyeHeight();
         double d2 = target.getZ() - target.getDeltaMovement().z * d - this.getZ();
         double d3 = Math.sqrt(d0 * d0 + d2 * d2);
         float f = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f1 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         this.setXRot(Mth.wrapDegrees(f1));
         float yaw = Mth.wrapDegrees(f);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         if (this.onGround()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x, motion.y + 0.1, motion.z);
         }

         if (this.distanceTo(target) > 6.0F) {
            Vec3 look = this.getLookAngle();
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x + look.x * 0.1, motion.y, motion.z + look.z * 0.1);
         }
      }
   }
}
