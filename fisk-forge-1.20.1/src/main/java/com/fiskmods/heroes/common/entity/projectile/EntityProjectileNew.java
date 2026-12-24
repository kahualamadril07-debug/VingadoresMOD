package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

public class EntityProjectileNew extends Entity implements Projectile, IEntityAdditionalSpawnData {
   public Entity owner;
   protected String shooterName = null;
   private Block inTile;
   protected int inData;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int ticksInGround;
   protected int ticksInAir;
   public boolean inGround;
   public int arrowShake;

   public EntityProjectileNew(Level world) {
      super(world);
      this.refreshDimensions(0.2F, 0.2F);
      this.renderDistanceWeight = 10.0;
      this.yOffset = 0.0F;
   }

   public EntityProjectileNew(Level world, double x, double y, double z) {
      this(world);
      this.setPos(x, y, z);
   }

   public EntityProjectileNew(Level world, LivingEntity entity) {
      this(world);
      this.owner = entity;
      this.shootFrom(entity);
   }

   protected void shootFrom(Entity shooter) {
      this.moveTo(
         shooter.getX(), shooter.getY() + shooter.getEyeHeight(), shooter.getZ(), shooter.yRot, shooter.xRot
      );
      this.posX = this.getX() - Mth.cos(this.yRot / 180.0F * (float) Math.PI) * 0.16F;
      this.getY() -= 0.1;
      this.posZ = this.getZ() - Mth.sin(this.yRot / 180.0F * (float) Math.PI) * 0.16F;
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.yOffset = 0.0F;
      this.motionX = -Mth.sin(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
      this.motionZ = Mth.cos(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
      this.motionY = -Mth.sin(this.xRot / 180.0F * (float) Math.PI);
      this.setThrowableHeading(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, this.getVelocityFactor(), this.getStrayFactor());
   }

   public void setThrowableHeading(double x, double y, double z, float speed, float stray) {
      float f = Mth.sqrt(x * x + y * y + z * z);
      x /= f;
      y /= f;
      z /= f;
      x += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      float f1 = Mth.sqrt(x * x + z * z);
      this.yRotO = this.yRot = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
      this.xRotO = this.xRot = (float)(Math.atan2(y, f1) * 180.0 / Math.PI);
      this.ticksInGround = 0;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int p_70056_9_) {
      this.setPos(x, y, z);
      this.setRotation(yaw, pitch);
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt(x * x + z * z);
         this.yRotO = this.yRot = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
         this.xRotO = this.xRot = (float)(Math.atan2(y, f) * 180.0 / Math.PI);
         this.xRotO = this.xRot;
         this.yRotO = this.yRot;
         this.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
         this.ticksInGround = 0;
      }
   }

   public Entity getShooter() {
      if (this.owner == null && this.shooterName != null) {
         this.owner = this.level.getPlayerByName(this.shooterName);
      }

      return this.owner;
   }

   protected void defineSynchedData() {
   }

   protected int getLifespan() {
      return 1200;
   }

   protected float getStrayFactor() {
      return 1.0F;
   }

   public float getVelocityFactor() {
      return 1.5F;
   }

   protected float getGravityVelocity() {
      return 0.05F;
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EnderMan);
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit != MovingObjectType.BLOCK) {
         this.onImpactEntity(mop);
      } else {
         this.onImpactBlock(mop);
      }
   }

   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.blockX;
      this.yTile = mop.blockY;
      this.zTile = mop.blockZ;
      this.inTile = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      this.inData = this.level.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      this.motionX = (float)(mop.hitVec.x - this.getX());
      this.motionY = (float)(mop.hitVec.y - this.getY());
      this.motionZ = (float)(mop.hitVec.z - this.getZ());
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      this.posX = this.getX() - this.getDeltaMovement().x / velocity * 0.05;
      this.posY = this.getY() - this.getDeltaMovement().y / velocity * 0.05;
      this.posZ = this.getZ() - this.getDeltaMovement().z / velocity * 0.05;
      this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
      this.inGround = true;
      this.arrowShake = 7;
      if (this.inTile.defaultBlockState() != Material.air) {
         this.inTile.entityInside(this.level, this.xTile, this.yTile, this.zTile, this);
      }
   }

   protected void onImpactEntity(MovingObjectPosition mop) {
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
         this.yRotO = this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
         this.xRotO = this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, f) * 180.0 / Math.PI);
      }

      Block block = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      if (block.defaultBlockState() != Material.air) {
         block.setBlockBoundsBasedOnState(this.level, this.xTile, this.yTile, this.zTile);
         AABB aabb = block.getCollisionShape(this.level, this.xTile, this.yTile, this.zTile);
         if (aabb != null && aabb.isVecInside(Vec3.create(this.getX(), this.getY(), this.getZ()))) {
            this.inGround = true;
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         int metadata = this.level.getBlockMetadata(this.xTile, this.yTile, this.zTile);
         if (block == this.inTile && metadata == this.inData) {
            this.ticksInGround++;
            if (this.ticksInGround == this.getLifespan()) {
               this.discard();
            }
         } else {
            this.inGround = false;
            this.motionX = this.getDeltaMovement().x * (this.random.nextFloat() * 0.2F);
            this.motionY = this.getDeltaMovement().y * (this.random.nextFloat() * 0.2F);
            this.motionZ = this.getDeltaMovement().z * (this.random.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         Vec3 vec31 = Vec3.create(this.getX(), this.getY(), this.getZ());
         Vec3 vec3 = Vec3.create(
            this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z
         );
         MovingObjectPosition mop = this.level.rayTraceBlocks(vec31, vec3, false, true, false);
         vec31 = Vec3.create(this.getX(), this.getY(), this.getZ());
         vec3 = Vec3.create(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
         if (mop != null) {
            vec3 = Vec3.create(mop.hitVec.x, mop.hitVec.y, mop.hitVec.z);
         }

         List<Entity> list = this.level
            .getEntities(this, this.getBoundingBox().addCoord(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z).expand(1.0, 1.0, 1.0));
         Entity entity = null;
         double d0 = 0.0;

         for (Entity entity1 : list) {
            if (entity1.canBeCollidedWith() && (entity1 != this.owner || this.ticksInAir >= 5)) {
               float f1 = 0.3F;
               AABB aabb = entity1.getBoundingBox().expand(f1, f1, f1);
               MovingObjectPosition mop1 = aabb.calculateIntercept(vec31, vec3);
               if (mop1 != null) {
                  double d1 = vec31.distanceTo(mop1.hitVec);
                  if (d1 < d0 || d0 == 0.0) {
                     entity = entity1;
                     d0 = d1;
                  }
               }
            }
         }

         if (entity != null) {
            mop = new MovingObjectPosition(entity);
         }

         if (mop != null && mop.entityHit != null && mop.entityHit instanceof Player) {
            Player player = (Player)mop.entityHit;
            if (player.getAbilities.invulnerable || this.owner instanceof Player && !((Player)this.owner).canAttackPlayer(player)
               )
             {
               mop = null;
            }
         }

         if (mop != null) {
            this.onImpact(mop);
            this.motionX = this.motionY = this.motionZ = 0.0;
         }

         if (!this.inGround) {
            this.posX = this.getX() + this.getDeltaMovement().x;
            this.posY = this.getY() + this.getDeltaMovement().y;
            this.posZ = this.getZ() + this.getDeltaMovement().z;
         } else {
            this.motionX = this.motionY = this.motionZ = 0.0;
         }

         float f2 = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
         this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
         this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, f2) * 180.0 / Math.PI);

         while (this.xRot - this.xRotO < -180.0F) {
            this.xRotO -= 360.0F;
         }

         while (this.xRot - this.xRotO >= 180.0F) {
            this.xRotO += 360.0F;
         }

         while (this.yRot - this.yRotO < -180.0F) {
            this.yRotO -= 360.0F;
         }

         while (this.yRot - this.yRotO >= 180.0F) {
            this.yRotO += 360.0F;
         }

         this.xRot = this.xRotO + (this.xRot - this.xRotO) * 0.2F;
         this.yRot = this.yRotO + (this.yRot - this.yRotO) * 0.2F;
         float f3 = 0.99F;
         float f1 = 0.05F;
         if (this.isInWater()) {
            for (int l = 0; l < 4; l++) {
               float f4 = 0.25F;
               this.level
                  .spawnParticle(
                     "bubble",
                     this.getX() - this.getDeltaMovement().x * f4,
                     this.getY() - this.getDeltaMovement().y * f4,
                     this.getZ() - this.getDeltaMovement().z * f4,
                     this.getDeltaMovement().x,
                     this.getDeltaMovement().y,
                     this.getDeltaMovement().z
                  );
            }

            f3 = 0.8F;
         }

         if (this.isWet()) {
            this.extinguish();
         }

         this.getDeltaMovement().x *= f3;
         this.getDeltaMovement().y *= f3;
         this.getDeltaMovement().z *= f3;
         this.motionY = this.getDeltaMovement().y - ASMHooks.getEntityGravity(f1, this);
         this.setPos(this.getX(), this.getY(), this.getZ());
         this.doBlockCollisions();
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      compound.putInt("inTile", Block.getIdFromBlock(this.inTile));
      compound.putByte("inData", (byte)this.inData);
      compound.putByte("shake", (byte)this.arrowShake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.owner instanceof Player) {
         this.shooterName = this.owner.getName().getString();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      this.inTile = Block.getBlockById(compound.getInt("inTile"));
      this.inData = compound.getByte("inData") & 255;
      this.arrowShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.shooterName = compound.getString("shooter");
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }
   }

   protected boolean canTriggerWalking() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean canAttackWithItem() {
      return false;
   }

   public void writeSpawnData(ByteBuf buffer) {
      buffer.writeInt(this.owner != null ? this.owner.getId() : -1);
   }

   public void readSpawnData(ByteBuf buffer) {
      Entity shooter = this.level.getEntityByID(buffer.readInt());
      if (shooter instanceof LivingEntity) {
         this.owner = shooter;
      }
   }
}
