package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public abstract class AbstractEntityWeb extends EntityProjectile implements IPiercingProjectile, IButtonActivator {
   public DamageProfile damageProfile = DamageProfiles.IMPACT_WEB;
   private int shootSide = -1;
   public int blockSide;
   private boolean velocityInitialized;
   private float shootYaw;
   private float shootPitch;
   public float grappleTimer;
   public float prevGrappleTimer;

   public AbstractEntityWeb(Level world) {
      super(world);
      this.refreshDimensions(0.3F, 0.3F);
   }

   public AbstractEntityWeb(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.refreshDimensions(0.3F, 0.3F);
   }

   public AbstractEntityWeb(Level world, LivingEntity shooter, DamageProfile profile, int side) {
      super(world, shooter);
      this.refreshDimensions(0.3F, 0.3F);
      this.damageProfile = profile;
      this.shootSide = side;
      this.shootFrom(shooter, 1.0F);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }

   @Override
   protected void shootFrom(Entity shooter, float velocity) {
      if (this.shootSide != -1) {
         if (this.velocityInitialized) {
            Random random = new Random(this.getId());
            random.setSeed(random.nextLong());
            float f = this.getStrayFactor() * 8.0F;
            float dyaw = (0.5F - random.nextFloat()) * f;
            float dpitch = (0.5F - random.nextFloat()) * f;
            this.setRotation(this.shootYaw + dyaw, this.shootPitch + dpitch);
            this.motionX = -Mth.sin(this.yRot / 180.0F * (float) Math.PI)
               * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
            this.motionZ = Mth.cos(this.yRot / 180.0F * (float) Math.PI)
               * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
            this.motionY = -Mth.sin(this.xRot / 180.0F * (float) Math.PI);
            this.setThrowableHeading(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, velocity * this.getVelocityFactor(), 0.0F);
         } else if (!shooter.level.isClientSide) {
            float f = (this.shootSide == 0 ? 1 : -1) * 0.17F;
            this.moveTo(
               shooter.getX(),
               shooter.getBoundingBox().minY + shooter.height * 0.8F,
               shooter.getZ(),
               this.shootYaw = shooter.yRot,
               this.shootPitch = shooter.xRot
            );
            this.posX = this.getX() - Mth.cos(this.yRot / 180.0F * (float) Math.PI) * f;
            this.getY() -= 0.1;
            this.posZ = this.getZ() - Mth.sin(this.yRot / 180.0F * (float) Math.PI) * f;
            this.setPos(this.getX(), this.getY(), this.getZ());
            this.yOffset = 0.0F;
         }
      }
   }

   @Override
   public float getVelocityFactor() {
      return 7.5F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.02F;
   }

   @Override
   public float getStrayFactor() {
      return 0.25F;
   }

   @Override
   public int getLifespan() {
      return 120;
   }

   protected boolean isInGround() {
      return this.inGround;
   }

   @Override
   public void onUpdate() {
      if (!this.velocityInitialized) {
         this.velocityInitialized = true;
         this.shootFrom(this.getShooter(), 1.0F);
         this.yRot = this.xRot = 0.0F;
      }

      super.onUpdate();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.isInGround() && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.5F, 1.0F);
      }

      if (this.tickCount > this.getLifespan()) {
         this.discard();
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeWebDamage(this, this.getShooter());
   }

   @Override
   protected float calculateDamage(Entity entityHit) {
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      return Math.min(velocity / this.getVelocityFactor() / 0.96F, 1.0F);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
      Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
      this.blockSide = mop.sideHit;
      if (dir.offsetX != 0) {
         this.posX = mop.blockX + (dir.offsetX > 0 ? block.getBlockBoundsMaxX() : block.getBlockBoundsMinX()) + dir.offsetX * this.width / 2.0F;
         this.motionX = 0.0;
      }

      if (dir.offsetY != 0) {
         this.posY = mop.blockY + (dir.offsetY > 0 ? block.getBlockBoundsMaxY() : block.getBlockBoundsMinY() - this.height);
         this.motionY = 0.0;
      }

      if (dir.offsetZ != 0) {
         this.posZ = mop.blockZ + (dir.offsetZ > 0 ? block.getBlockBoundsMaxZ() : block.getBlockBoundsMinZ()) + dir.offsetZ * this.width / 2.0F;
         this.motionZ = 0.0;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.entityHit != null) {
         float dmg = this.calculateDamage(mop.entityHit);
         if (dmg > 0.0F) {
            if (this.damageProfile
               .apply(mop.entityHit, this.getShooter(), (DamageSource & IExtendedDamage)this.getDamageSource(mop.entityHit), dmg, false)) {
               if (this.canTargetEntity(mop.entityHit)) {
                  this.discard();
               }
            } else if (mop.entityHit.isAlive()) {
               this.getDeltaMovement().x *= -0.1;
               this.getDeltaMovement().y *= -0.1;
               this.getDeltaMovement().z *= -0.1;
               this.yRot += 180.0F;
               this.yRotO += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      if (buf.readBoolean()) {
         this.inGround = true;
         this.velocityInitialized = true;
      } else {
         this.shootYaw = buf.readFloat();
         this.shootPitch = buf.readFloat();
         this.shootSide = buf.readByte();
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      if (this.inGround) {
         buf.writeBoolean(true);
      } else {
         buf.writeBoolean(false);
         buf.writeFloat(this.shootYaw);
         buf.writeFloat(this.shootPitch);
         buf.writeByte(this.shootSide);
      }
   }
}
