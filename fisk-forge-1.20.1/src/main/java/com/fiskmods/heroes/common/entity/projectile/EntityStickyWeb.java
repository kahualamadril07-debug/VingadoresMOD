package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.Vectors;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class EntityStickyWeb extends AbstractEntityWeb implements MessageHookEntity.IHookingEntity {
   public LivingEntity hitEntity;
   public int maxLifespan;
   public Vec3 hitOffset;
   public float yawOffset;

   public EntityStickyWeb(Level world) {
      super(world);
   }

   public EntityStickyWeb(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityStickyWeb(Level world, LivingEntity shooter, int dissolve, int side) {
      super(world, shooter, null, side);
      this.maxLifespan = dissolve;
   }

   @Override
   public void hook(Entity entity) {
      this.hitEntity = (LivingEntity)entity;
   }

   @Override
   protected boolean isInGround() {
      return this.inGround || this.hitEntity != null;
   }

   @Override
   public int getLifespan() {
      return this.maxLifespan;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.hitEntity != null) {
         this.ignoreFrustumCheck = true;
         if (!this.hitEntity.isDead) {
            this.posX = this.hitEntity.posX;
            this.posY = this.hitEntity.boundingBox.minY + this.hitEntity.height / 2.0F;
            this.posZ = this.hitEntity.posZ;
            if (this.hitOffset != null && this.hitOffset.yCoord < 0.5) {
               SHEntityData.getData(this.hitEntity).webSlowness++;
            }
         } else {
            this.setDead();
         }
      }
   }

   @Override
   protected void updatePosition() {
      if (this.hitEntity == null) {
         super.updatePosition();
      } else {
         this.motionX = this.motionY = this.motionZ = 0.0;
         this.setPosition(this.posX, this.posY, this.posZ);
      }
   }

   @Override
   public boolean canImpactEntity(Entity entity) {
      return true;
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (this.hitEntity == null && mop.entityHit != this.getShooter() && mop.entityHit instanceof LivingEntity) {
         this.yawOffset = mop.entityHit instanceof LivingEntity
            ? ((LivingEntity)mop.entityHit).renderYawOffset
            : mop.entityHit.rotationYaw;
         this.hitOffset = Vectors.rotateAroundY(
            Vec3.createVectorHelper(mop.entityHit.posX, mop.entityHit.boundingBox.minY, mop.entityHit.posZ)
               .subtract(mop.hitVec),
            Math.toRadians(this.yawOffset)
         );
         double d = this.hitOffset.yCoord;
         this.hitOffset.yCoord = 0.0;
         this.hitOffset = this.hitOffset.normalize();
         this.hitOffset.yCoord = Math.max(Math.min(d, mop.entityHit.height - 0.4F), 0.0);
         this.hookWithNotify(mop.entityHit);
      }
   }

   @Override
   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.maxLifespan = nbt.getInteger("Lifespan");
   }

   @Override
   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("Lifespan", this.maxLifespan);
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeInt(this.hitEntity != null ? this.hitEntity.getEntityId() : -1);
      buf.writeInt(this.maxLifespan);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.hitEntity = (LivingEntity)entity;
      }

      this.maxLifespan = buf.readInt();
   }
}
