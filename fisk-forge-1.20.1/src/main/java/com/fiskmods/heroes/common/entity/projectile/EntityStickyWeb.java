package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.Vectors;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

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
            this.posX = this.hitEntity.getX();
            this.posY = this.hitEntity.getBoundingBox().minY + this.hitEntity.height / 2.0F;
            this.posZ = this.hitEntity.getZ();
            if (this.hitOffset != null && this.hitOffset.y < 0.5) {
               SHEntityData.getData(this.hitEntity).webSlowness++;
            }
         } else {
            this.discard();
         }
      }
   }

   @Override
   protected void updatePosition() {
      if (this.hitEntity == null) {
         super.updatePosition();
      } else {
         this.motionX = this.motionY = this.motionZ = 0.0;
         this.setPos(this.getX(), this.getY(), this.getZ());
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
            : mop.entityHit.yRot;
         this.hitOffset = Vectors.yRot(
            Vec3.create(mop.entityHit.getX(), mop.entityHit.getBoundingBox().minY, mop.entityHit.getZ())
               .subtract(mop.hitVec),
            Math.toRadians(this.yawOffset)
         );
         double d = this.hitOffset.y;
         this.hitOffset.y = 0.0;
         this.hitOffset = this.hitOffset.normalize();
         this.hitOffset.y = Math.max(Math.min(d, mop.entityHit.height - 0.4F), 0.0);
         this.hookWithNotify(mop.entityHit);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.maxLifespan = nbt.getInt("Lifespan");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Lifespan", this.maxLifespan);
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeInt(this.hitEntity != null ? this.hitEntity.getId() : -1);
      buf.writeInt(this.maxLifespan);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.hitEntity = (LivingEntity)entity;
      }

      this.maxLifespan = buf.readInt();
   }
}
