package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.block.FTBlocks;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.GrenadeExplosion;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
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
      this.setSize(0.2F, 0.2F);
      this.renderDistanceWeight = 10.0;
   }

   public EntityGrenade(Level world, LivingEntity entity, DamageProfile profile, boolean instant, boolean self, int fuse, float r) {
      super(world, entity);
      this.setSize(0.2F, 0.2F);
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

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.isInstant = nbt.getBoolean("Instant");
      this.affectsUser = nbt.getBoolean("AffectsUser");
      this.fuseTime = nbt.getShort("FuseTime");
      this.radius = nbt.getFloat("Radius");
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }

      this.throwerName = nbt.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setBoolean("Instant", this.isInstant);
      nbt.setBoolean("AffectsUser", this.affectsUser);
      nbt.setShort("FuseTime", (short)this.fuseTime);
      nbt.setFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof Player) {
         this.throwerName = this.thrower.getCommandSenderName();
      }

      nbt.setString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote) {
         this.prevSpinX = this.spinX;
         this.prevSpinY = this.spinY;
         float vel = Mth.sqrt_double(
            this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
         );
         this.spinX = this.spinX - Mth.cos(this.angle) * vel;
         this.spinY = this.spinY - Mth.sin(this.angle) * vel;
      }

      if (!this.worldObj.isRemote && this.ticksExisted > this.fuseTime) {
         this.explode();
      }
   }

   public void explode() {
      GrenadeExplosion.execute(
         this.worldObj,
         this.getThrower(),
         this,
         this.posX,
         this.posY,
         this.posZ,
         this.radius,
         this.damageProfile,
         this.affectsUser
      );
      this.setDead();
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (FTHelper.isFiskTagActive(this.worldObj)) {
         if (mop.entityHit instanceof Player
            && (
               !FTPlayerData.PlayerState.get((Player)mop.entityHit).isPlaying()
                  || this.getThrower() != null && ((Player)mop.entityHit).isOnSameTeam(this.getThrower())
            )) {
            return;
         }

         if (mop.typeOfHit == MovingObjectType.BLOCK
            && this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ) == FTBlocks.barrier) {
            return;
         }
      }

      if (mop.entityHit != null && mop.hitVec != null) {
         this.posX = mop.hitVec.xCoord;
         this.posY = mop.hitVec.yCoord;
         this.posZ = mop.hitVec.zCoord;
      }

      if (this.isInstant && !this.worldObj.isRemote) {
         this.explode();
      } else {
         float velocity = Mth.sqrt_double(
            this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
         );
         float f = 0.3F;
         if (velocity > 0.1F) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
            if (block.getMaterial() != Material.air) {
               block.onEntityCollidedWithBlock(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, this);
            }

            if (block.getCollisionBoundingBoxFromPool(this.worldObj, mop.blockX, mop.blockY, mop.blockZ) != null) {
               this.motionX = this.motionX * ((1 - Math.abs(dir.offsetX) * 2) * f);
               this.motionY = this.motionY * ((1 - Math.abs(dir.offsetY) * 2) * f);
               this.motionZ = this.motionZ * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               this.angle = this.angle + (velocity * this.rand.nextFloat() + 1.0F);
            }
         } else {
            this.motionX = this.motionY = this.motionZ = 0.0;
         }
      }
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.worldObj.getPlayerEntityByName(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.thrower = (LivingEntity)entity;
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.getEntityId() : -1);
   }
}
