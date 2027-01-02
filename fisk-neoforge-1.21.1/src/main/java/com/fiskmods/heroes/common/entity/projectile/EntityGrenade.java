// Port fiel de EntityGrenade (1.7.10): granada com pavio (fuse) e ricochete amortecido.
// NOTA (1.21.1): ramo FTBlocks.barrier (bloco fisktag) adiado com o engine fisktag;
// spawn data (thrower) via SynchedEntityData.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityGrenade extends ThrowableItemProjectile {
   private static final EntityDataAccessor<Integer> THROWER_ID = SynchedEntityData.defineId(EntityGrenade.class, EntityDataSerializers.INT);

   private DamageProfile damageProfile = DamageProfiles.GRENADE;
   private LivingEntity thrower;
   private String throwerName;
   private boolean isInstant;
   private boolean affectsUser = true;
   private int fuseTime = 50;
   private float radius = 3.0F;
   private float angle;
   public float spinX;
   public float prevSpinX;
   public float spinY;
   public float prevSpinY;
   public Object tempServerData;

   public EntityGrenade(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public void initGrenade(LivingEntity entity, DamageProfile profile, boolean instant, boolean self, int fuse, float r) {
      this.setOwner(entity);
      this.thrower = entity;
      this.entityData.set(THROWER_ID, entity.getId());
      this.damageProfile = profile;
      this.isInstant = instant;
      this.affectsUser = self;
      this.fuseTime = fuse;
      this.radius = r;
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.75F, 1.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(THROWER_ID, -1);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.075F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Instant", this.isInstant);
      compound.putBoolean("AffectsUser", this.affectsUser);
      compound.putShort("FuseTime", (short)this.fuseTime);
      compound.putFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }

      if ((this.throwerName == null || this.throwerName.isEmpty()) && this.thrower instanceof Player p) {
         this.throwerName = p.getName().getString();
      }

      compound.putString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.isInstant = compound.getBoolean("Instant");
      this.affectsUser = compound.getBoolean("AffectsUser");
      this.fuseTime = compound.getShort("FuseTime");
      this.radius = compound.getFloat("Radius");
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }

      this.throwerName = compound.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.isEmpty()) {
         this.throwerName = null;
      }
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      if (this.level().isClientSide()) {
         this.prevSpinX = this.spinX;
         this.prevSpinY = this.spinY;
         float vel = (float)this.getDeltaMovement().length();
         this.spinX = this.spinX - Mth.cos(this.angle) * vel;
         this.spinY = this.spinY - Mth.sin(this.angle) * vel;
      }

      if (!this.level().isClientSide() && this.tickCount > this.fuseTime) {
         this.explode();
      }
   }

   public void explode() {
      com.fiskmods.heroes.common.world.sfx.GrenadeExplosion.execute(
         this.level(),
         this.getThrower(),
         this,
         this.getX(),
         this.getY(),
         this.getZ(),
         this.radius,
         this.damageProfile,
         this.affectsUser
      );
      this.discard();
   }

   @Override
   protected void onHit(HitResult result) {
      if (FTHelper.isFiskTagActive(this.level())) {
         if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof Player hitPlayer
            && (!FTPlayerData.PlayerState.get(hitPlayer).isPlaying()
               || this.getOwner() != null && hitPlayer.isAlliedTo(this.getOwner()))) {
            return;
         }

         if (result instanceof BlockHitResult blockHit
            && this.level().getBlockState(blockHit.getBlockPos()).getBlock() == FTBlocks.barrier) {
            return;
         }
      }
      if (result.getLocation() != null && !(result instanceof EntityHitResult)) {
         this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
      }

      float velocity = (float)this.getDeltaMovement().length();
      if (this.isInstant && !this.level().isClientSide()) {
         this.explode();
      } else if (result instanceof BlockHitResult blockHit) {
         float f = 0.3F;
         if (velocity > 0.1F) {
            net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(blockHit.getBlockPos());
            if (!state.isAir()) {
               state.onProjectileHit(this.level(), state, blockHit, this);
            }

            if (!state.getCollisionShape(this.level(), blockHit.getBlockPos()).isEmpty()) {
               Vec3 motion = this.getDeltaMovement();
               net.minecraft.core.Direction dir = blockHit.getDirection();
               this.setDeltaMovement(
                  motion.x * ((1 - Math.abs(dir.getStepX()) * 2) * f),
                  motion.y * ((1 - Math.abs(dir.getStepY()) * 2) * f),
                  motion.z * ((1 - Math.abs(dir.getStepZ()) * 2) * f)
               );
               this.angle = this.angle + (velocity * this.getRandom().nextFloat() + 1.0F);
            }
         } else {
            this.setDeltaMovement(0.0, 0.0, 0.0);
         }
      } else if (velocity <= 0.1F) {
         this.setDeltaMovement(0.0, 0.0, 0.0);
      }
   }

   private static Player findPlayerByName(Level level, String name) {
      for (Player player : level.players()) {
         if (player.getName().getString().equals(name)) {
            return player;
         }
      }

      return null;
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && !this.throwerName.isEmpty()) {
         Entity found = findPlayerByName(this.level(), this.throwerName);
         this.thrower = found instanceof LivingEntity living ? living : null;
      }

      if (this.thrower == null && this.entityData.get(THROWER_ID) >= 0) {
         Entity found = this.level().getEntity(this.entityData.get(THROWER_ID));
         this.thrower = found instanceof LivingEntity living ? living : null;
      }

      return this.thrower;
   }
}
