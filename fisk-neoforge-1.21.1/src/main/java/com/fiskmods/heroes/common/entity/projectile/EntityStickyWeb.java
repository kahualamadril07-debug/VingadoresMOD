// Port fiel de EntityStickyWeb (1.7.10): teia que cola na entidade e desacelera (webSlowness).
// NOTA (1.21.1): MessageHookEntity (rede F7) adiado — hook/hookWithNotify locais (precedente F6y);
// spawn data (hitEntity/maxLifespan) via SynchedEntityData (id inteiro).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityStickyWeb extends AbstractEntityWeb {
   private static final EntityDataAccessor<Integer> HIT_ENTITY_ID = SynchedEntityData.defineId(EntityStickyWeb.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> MAX_LIFESPAN = SynchedEntityData.defineId(EntityStickyWeb.class, EntityDataSerializers.INT);

   public EntityLivingBase hitEntity;
   public Vec3 hitOffset;
   public float yawOffset;

   public EntityStickyWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
      this.entityData.set(HIT_ENTITY_ID, -1);
      this.entityData.set(MAX_LIFESPAN, 0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HIT_ENTITY_ID, -1);
      builder.define(MAX_LIFESPAN, 0);
   }

   public void initSticky(LivingEntity shooter, int dissolve, int side) {
      this.initShoot(shooter, null, side);
      this.entityData.set(MAX_LIFESPAN, dissolve);
   }

   public int getMaxLifespan() {
      return this.entityData.get(MAX_LIFESPAN);
   }

   // fiel: hook (MessageHookEntity.IHookingEntity) — local no port (rede F7)
   public void hook(Entity entity) {
      this.hitEntity = (LivingEntity)entity;
      this.entityData.set(HIT_ENTITY_ID, entity.getId());
   }

   public void hookWithNotify(Entity entity) {
      this.hook(entity);
   }

   @Override
   protected boolean isInGround() {
      return this.inGround || this.hitEntity != null;
   }

   @Override
   public int getLifespan() {
      return this.getMaxLifespan();
   }

   @Override
   public void tick() {
      super.tick();
      if (this.hitEntity == null && this.entityData.get(HIT_ENTITY_ID) >= 0 && this.level().getEntity(this.entityData.get(HIT_ENTITY_ID)) instanceof LivingEntity living) {
         this.hitEntity = living;
      }

      if (this.hitEntity != null) {
         this.noCulling = true;
         if (this.hitEntity.isAlive()) {
            this.setPos(this.hitEntity.getX(), this.hitEntity.getY() + this.hitEntity.getBbHeight() / 2.0F, this.hitEntity.getZ());
            if (this.hitOffset != null && this.hitOffset.y < 0.5) {
               SHEntityData data = SHEntityData.getData(this.hitEntity);
               if (data != null) {
                  data.webSlowness++;
               }
            }
         } else {
            this.discard();
         }
      }
   }

   @Override
   public void move(net.minecraft.world.entity.MoverType type, Vec3 pos) {
      if (this.hitEntity == null) {
         super.move(type, pos);
      } else {
         this.setDeltaMovement(0.0, 0.0, 0.0);
         this.setPos(this.getX(), this.getY(), this.getZ());
      }
   }

   public boolean canImpactEntity(Entity entity) {
      return true;
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      Entity entityHit = result.getEntity();
      if (this.hitEntity == null && entityHit != this.getShooter() && entityHit instanceof LivingEntity living) {
         this.yawOffset = living.yBodyRot;
         Vec3 hitOffset = Vectors.rotateAroundY(
            new Vec3(living.getX(), living.getY(), living.getZ()).subtract(result.getLocation()),
            Math.toRadians(this.yawOffset)
         );
         double d = hitOffset.y;
         hitOffset = new Vec3(hitOffset.x, 0.0, hitOffset.z);
         Vec3 normalized = hitOffset.length() > 0.0 ? hitOffset.normalize() : hitOffset;
         this.hitOffset = new Vec3(
            normalized.x,
            Math.max(Math.min(d, living.getBbHeight() - 0.4F), 0.0),
            normalized.z
         );
         this.hookWithNotify(entityHit);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("Lifespan", this.getMaxLifespan());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.entityData.set(MAX_LIFESPAN, compound.getInt("Lifespan"));
   }
}
