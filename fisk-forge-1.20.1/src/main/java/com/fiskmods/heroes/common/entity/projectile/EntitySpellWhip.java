package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityContainer;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntitySpellWhip extends ThrowableProjectile implements IEntityAdditionalSpawnData, MessageHookEntity.IHookingEntity {
   private final EntityContainer<Entity> targetContainer = new EntityContainer<>(Entity.class, this);
   public LivingEntity casterEntity;
   public float stretch;
   public float prevStretch;
   public float whipPull;
   public float prevWhipPull;
   private WhipDamage whipDamage = new WhipDamage();

   public EntitySpellWhip(Level world) {
      super(world);
      this.ignoreFrustumCheck = true;
   }

   public EntitySpellWhip(Level world, LivingEntity entity, WhipDamage damage) {
      super(world, entity);
      this.setCaster(entity);
      this.ignoreFrustumCheck = true;
      this.whipDamage = damage;
   }

   protected void defineSynchedData() {
      this.entityData.addObject(2, "");
   }

   public String getCasterUUID() {
      return this.entityData.getWatchableObjectString(2);
   }

   public void setCasterUUID(String uuid) {
      this.entityData.updateObject(2, uuid);
   }

   public void setCaster(LivingEntity caster) {
      this.casterEntity = caster;
      this.setCasterUUID(caster.getUUID().toString());
   }

   public LivingEntity getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         return this.casterEntity = uuid == null ? null : this.level.getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public Entity getTarget() {
      return this.targetContainer.get();
   }

   protected float getGravityVelocity() {
      return 0.025F;
   }

   protected float func_70182_d() {
      return 2.5F;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   @Override
   public void hook(Entity entity) {
      this.targetContainer.set(entity);
   }

   public void onUpdate() {
      super.onUpdate();
      this.prevStretch = this.stretch;
      this.prevWhipPull = this.whipPull;
      LivingEntity caster = this.getCaster();
      Entity hooked = this.targetContainer.get();
      if (hooked != null && this.stretch < 1.0F) {
         this.stretch += 0.5F;
      }

      if (!(this.whipPull >= 1.0F) && caster != null) {
         if (this.whipPull > 0.0F || caster.isSwingInProgress && this.tickCount > 10) {
            this.whipPull += 0.25F;
         }

         if (caster.swingProgress > 0.0F && caster.prevSwingProgress == 0.0F && hooked != null) {
            double d0 = caster.getX() - this.getX();
            double d1 = caster.getY() - this.getY();
            double d2 = caster.getZ() - this.getZ();
            double d3 = Mth.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            hooked.getDeltaMovement().x += d0 / d3 * 2.0;
            hooked.getDeltaMovement().y += d1 / d3 / 2.0;
            hooked.getDeltaMovement().z += d2 / d3 * 2.0;
         }

         if (!this.level.isClientSide) {
            if (hooked != null) {
               if (this.tickCount % this.whipDamage.getBurnFrequency() == 0) {
                  hooked.hurtResistantTime = 0;
                  this.whipDamage.burnProfile.apply(hooked, SHHelper.filterDuplicate(caster), ModDamageSources.ELDRITCH_WHIP, false);
               }

               double d = 0.5;
               hooked.getDeltaMovement().x *= d;
               hooked.getDeltaMovement().z *= d;
            }

            if (caster.isDead
               || !caster.isAlive()
               || this.distanceToSqr(caster) > 1024.0
               || caster.getMainHandItem() != null
               || Vars.SHIELD_BLOCKING.get(caster)) {
               this.discard();
               return;
            }
         }

         if (hooked != null) {
            if (!hooked.isDead) {
               this.posX = hooked.getX();
               this.posY = hooked.getBoundingBox().minY + hooked.height / 2.0F;
               this.posZ = hooked.getZ();
               return;
            }

            this.targetContainer.set(null);
         }
      } else {
         super.discard();
      }
   }

   public boolean writeToNBTOptional(CompoundTag nbt) {
      return this.getCaster() instanceof Player && super.writeToNBTOptional(nbt);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      nbt.put("Target", this.targetContainer.save(new CompoundTag()));
      if (nbt.contains("WhipDamage", 10)) {
         this.whipDamage.readAdditionalSaveData(nbt.getCompound("WhipDamage"));
      }

      if (nbt.contains("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (s.length() > 0) {
            this.setCasterUUID(s);
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      this.targetContainer.readFromNBT(nbt.getCompound("Target"));
      nbt.put("WhipDamage", this.whipDamage.addAdditionalSaveData(new CompoundTag()));
      if (this.getCasterUUID() != null) {
         nbt.putString("OwnerUUID", this.getCasterUUID());
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (this.targetContainer.get() == null) {
         if (SHHelper.shouldIgnoreCollision(this.level, mop)) {
            return;
         }

         if (mop.entityHit != null) {
            if (!this.level.isClientSide && mop.entityHit != this.casterEntity) {
               if (mop.entityHit instanceof EntitySpellDuplicate) {
                  EntitySpellDuplicate entity = (EntitySpellDuplicate)mop.entityHit;
                  if (entity.isOwner(this.casterEntity)) {
                     return;
                  }

                  if (this.casterEntity instanceof EntitySpellDuplicate && ((EntitySpellDuplicate)this.casterEntity).isOwner(entity.getOwner())) {
                     return;
                  }
               } else if (this.casterEntity instanceof EntitySpellDuplicate && ((EntitySpellDuplicate)this.casterEntity).isOwner(mop.entityHit)) {
                  return;
               }

               this.hookWithNotify(mop.entityHit);
               this.whipDamage.damageProfile.apply(mop.entityHit, SHHelper.filterDuplicate(this.casterEntity), ModDamageSources.ELDRITCH_WHIP, false);
            }
         } else {
            this.motionX = this.motionY = this.motionZ = 0.0;
            if (!this.level.isClientSide) {
               this.discard();
            }
         }
      }
   }

   public void discard() {
      if (this.whipPull == 0.0F) {
         this.whipPull += 0.25F;
      }
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }

      this.targetContainer.readSpawnData(buf);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getId() : -1);
      this.targetContainer.writeSpawnData(buf);
   }
}
