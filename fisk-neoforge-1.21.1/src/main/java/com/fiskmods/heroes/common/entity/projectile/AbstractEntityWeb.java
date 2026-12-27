// Port fiel de AbstractEntityWeb (1.7.10): projétil de teia com disparo em dois tempos.
// NOTA (1.21.1): spawn data (yaw/pitch/side/inGround) vira SynchedEntityData;
// shootFrom reimplementado com setPos/setDeltaMovement; ajustes de face de bloco via
// shape do bloco; gravidade custom compensada no chamador (subclasses).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractEntityWeb extends EntityProjectile implements IPiercingProjectile, IButtonActivator {
   private static final EntityDataAccessor<Integer> SHOOT_SIDE = SynchedEntityData.defineId(AbstractEntityWeb.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> SHOOT_YAW = SynchedEntityData.defineId(AbstractEntityWeb.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> SHOOT_PITCH = SynchedEntityData.defineId(AbstractEntityWeb.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> VELOCITY_INITIALIZED = SynchedEntityData.defineId(AbstractEntityWeb.class, EntityDataSerializers.BOOLEAN);

   public DamageProfile damageProfile = DamageProfiles.IMPACT_WEB;
   public int blockSide;
   public float grappleTimer;
   public float prevGrappleTimer;

   public AbstractEntityWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
      this.setSize(0.3F, 0.3F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SHOOT_SIDE, -1);
      builder.define(SHOOT_YAW, 0.0F);
      builder.define(SHOOT_PITCH, 0.0F);
      builder.define(VELOCITY_INITIALIZED, false);
   }

   public void initShoot(LivingEntity shooter, DamageProfile profile, int side) {
      this.damageProfile = profile;
      this.entityData.set(SHOOT_SIDE, side);
      this.shootFrom(shooter, 1.0F);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }

   protected void shootFrom(Entity shooter, float velocity) {
      int shootSide = this.entityData.get(SHOOT_SIDE);
      if (shootSide != -1) {
         if (this.entityData.get(VELOCITY_INITIALIZED)) {
            Random rand = new Random(this.getId());
            rand.setSeed(rand.nextLong());
            float f = this.getStrayFactor() * 8.0F;
            float dyaw = (0.5F - rand.nextFloat()) * f;
            float dpitch = (0.5F - rand.nextFloat()) * f;
            float yaw = this.entityData.get(SHOOT_YAW) + dyaw;
            float pitch = this.entityData.get(SHOOT_PITCH) + dpitch;
            this.setYRot(yaw);
            this.setXRot(pitch);
            double yawRad = Math.toRadians(yaw);
            double pitchRad = Math.toRadians(pitch);
            Vec3 dir = new Vec3(-Math.sin(yawRad) * Math.cos(pitchRad), -Math.sin(pitchRad), Math.cos(yawRad) * Math.cos(pitchRad));
            double speed = velocity * this.getVelocityFactor();
            this.setDeltaMovement(dir.x * speed, dir.y * speed, dir.z * speed);
         } else if (!this.level().isClientSide()) {
            float f = (shootSide == 0 ? 1 : -1) * 0.17F;
            this.entityData.set(SHOOT_YAW, shooter.getYRot());
            this.entityData.set(SHOOT_PITCH, shooter.getXRot());
            this.setPos(shooter.getX(), shooter.getY() + shooter.getEyeHeight() * 0.8F, shooter.getZ());
            double yawRad = Math.toRadians(shooter.getYRot());
            this.setPos(
               this.getX() - Math.cos(yawRad) * f,
               this.getY() - 0.1,
               this.getZ() - Math.sin(yawRad) * f
            );
            this.setDeltaMovement(0.0, 0.0, 0.0);
         }
      }
   }

   public float getVelocityFactor() {
      return 7.5F;
   }

   protected float getGravityVelocity() {
      return 0.02F;
   }

   public float getStrayFactor() {
      return 0.25F;
   }

   @Override
   protected int getLifespan() {
      return 120;
   }

   protected boolean isInGround() {
      return this.inGround;
   }

   @Override
   public void tick() {
      if (!this.entityData.get(VELOCITY_INITIALIZED)) {
         this.entityData.set(VELOCITY_INITIALIZED, true);
         Entity shooter = this.getShooter();
         if (shooter != null) {
            this.shootFrom(shooter, 1.0F);
         }
         this.setYRot(0.0F);
         this.setXRot(0.0F);
      }

      super.tick();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.isInGround() && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.5F, 1.0F);
      }

      if (this.tickCount > this.getLifespan()) {
         this.discard();
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeWebDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      Vec3 motion = this.getDeltaMovement();
      float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      super.onHitBlock(result);
      Direction dir = result.getDirection();
      BlockPos pos = result.getBlockPos();
      BlockState state = this.level().getBlockState(pos);
      Block block = state.getBlock();
      this.blockSide = dir.get3DDataValue();
      AABB bounds = state.getCollisionShape(this.level(), pos).bounds();
      if (bounds.equals(AABB.EMPTY)) {
         bounds = new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      }

      Vec3 posVec = this.position();
      if (dir.getAxis() == Direction.Axis.X) {
         this.setPos(pos.getX() + (dir.getStepX() > 0 ? bounds.maxX : bounds.minX) + dir.getStepX() * this.getBbWidth() / 2.0F, posVec.y, posVec.z);
         this.setDeltaMovement(0.0, this.getDeltaMovement().y, this.getDeltaMovement().z);
      }

      if (dir.getAxis() == Direction.Axis.Y) {
         this.setPos(posVec.x, pos.getY() + (dir.getStepY() > 0 ? bounds.maxY : bounds.minY - this.getBbHeight()), posVec.z);
         this.setDeltaMovement(this.getDeltaMovement().x, 0.0, this.getDeltaMovement().z);
      }

      if (dir.getAxis() == Direction.Axis.Z) {
         this.setPos(posVec.x, posVec.y, pos.getZ() + (dir.getStepZ() > 0 ? bounds.maxZ : bounds.minZ) + dir.getStepZ() * this.getBbWidth() / 2.0F);
         this.setDeltaMovement(this.getDeltaMovement().x, this.getDeltaMovement().y, 0.0);
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      Entity entityHit = result.getEntity();
      if (entityHit != null) {
         float dmg = this.calculateDamage(entityHit);
         if (dmg > 0.0F) {
            if (this.damageProfile.apply(entityHit, this.getShooter(), this.getDamageSource(entityHit), dmg, false)) {
               if (this.canTargetEntity(entityHit)) {
                  this.discard();
               }
            } else if (entityHit.isAlive()) {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x * -0.1, motion.y * -0.1, motion.z * -0.1);
               this.setYRot(this.getYRot() + 180.0F);
               this.setXRot(this.getXRot() + 180.0F);
               this.inGroundTime = 0;
            }
         }
      }
   }
}
