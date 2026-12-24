package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityGrenade extends ThrowableProjectile implements IEntityAdditionalSpawnData {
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

   public EntityGrenade(Level world) {
      super(world);
      this.refreshDimensions(0.2F, 0.2F);
      this.renderDistanceWeight = 10.0;
   }

   public EntityGrenade(Level world, LivingEntity entity, DamageProfile profile, boolean instant, boolean self, int fuse, float r) {
      super(world, entity);
      this.refreshDimensions(0.2F, 0.2F);
      this.thrower = entity;
      this.renderDistanceWeight = 10.0;
      this.damageProfile = profile;
      this.isInstant = instant;
      this.affectsUser = self;
      this.fuseTime = fuse;
      this.radius = r;
   }

   protected float getGravityVelocity() {
      return 0.075F;
   }

   protected float func_70182_d() {
      return 1.75F;
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.isInstant = nbt.getBoolean("Instant");
      this.affectsUser = nbt.getBoolean("AffectsUser");
      this.fuseTime = nbt.getShort("FuseTime");
      this.radius = nbt.getFloat("Radius");
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }

      this.throwerName = nbt.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("Instant", this.isInstant);
      nbt.putBoolean("AffectsUser", this.affectsUser);
      nbt.putShort("FuseTime", (short)this.fuseTime);
      nbt.putFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof Player) {
         this.throwerName = this.thrower.getName().getString();
      }

      nbt.putString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.level.isClientSide) {
         this.prevSpinX = this.spinX;
         this.prevSpinY = this.spinY;
         float vel = Mth.sqrt(
            this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
         );
         this.spinX = this.spinX - Mth.cos(this.angle) * vel;
         this.spinY = this.spinY - Mth.sin(this.angle) * vel;
      }

      if (!this.level.isClientSide && this.tickCount > this.fuseTime) {
         this.explode();
      }
   }

   public void explode() {
      GrenadeExplosion.execute(
         this.level,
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

   protected void onImpact(MovingObjectPosition mop) {
      if (FTHelper.isFiskTagActive(this.level)) {
         if (mop.entityHit instanceof Player
            && (
               !FTPlayerData.PlayerState.get((Player)mop.entityHit).isPlaying()
                  || this.getThrower() != null && ((Player)mop.entityHit).isOnSameTeam(this.getThrower())
            )) {
            return;
         }

         if (mop.typeOfHit == MovingObjectType.BLOCK
            && this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ) == FTBlocks.barrier) {
            return;
         }
      }

      if (mop.entityHit != null && mop.hitVec != null) {
         this.posX = mop.hitVec.x;
         this.posY = mop.hitVec.y;
         this.posZ = mop.hitVec.z;
      }

      if (this.isInstant && !this.level.isClientSide) {
         this.explode();
      } else {
         float velocity = Mth.sqrt(
            this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
         );
         float f = 0.3F;
         if (velocity > 0.1F) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
            if (block.defaultBlockState() != Material.air) {
               block.entityInside(this.level, mop.blockX, mop.blockY, mop.blockZ, this);
            }

            if (block.getCollisionShape(this.level, mop.blockX, mop.blockY, mop.blockZ) != null) {
               this.motionX = this.getDeltaMovement().x * ((1 - Math.abs(dir.offsetX) * 2) * f);
               this.motionY = this.getDeltaMovement().y * ((1 - Math.abs(dir.offsetY) * 2) * f);
               this.motionZ = this.getDeltaMovement().z * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               this.angle = this.angle + (velocity * this.random.nextFloat() + 1.0F);
            }
         } else {
            this.motionX = this.motionY = this.motionZ = 0.0;
         }
      }
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.level.getPlayerByName(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.thrower = (LivingEntity)entity;
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.getId() : -1);
   }
}
