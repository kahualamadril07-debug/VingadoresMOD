package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityContainer;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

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

   protected void entityInit() {
      this.dataWatcher.addObject(2, "");
   }

   public String getCasterUUID() {
      return this.dataWatcher.getWatchableObjectString(2);
   }

   public void setCasterUUID(String uuid) {
      this.dataWatcher.updateObject(2, uuid);
   }

   public void setCaster(LivingEntity caster) {
      this.casterEntity = caster;
      this.setCasterUUID(caster.getUniqueID().toString());
   }

   public LivingEntity getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         return this.casterEntity = uuid == null ? null : this.worldObj.getPlayerEntityByUUID(uuid);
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
         if (this.whipPull > 0.0F || caster.isSwingInProgress && this.ticksExisted > 10) {
            this.whipPull += 0.25F;
         }

         if (caster.swingProgress > 0.0F && caster.prevSwingProgress == 0.0F && hooked != null) {
            double d0 = caster.posX - this.posX;
            double d1 = caster.posY - this.posY;
            double d2 = caster.posZ - this.posZ;
            double d3 = Mth.sqrt_double(d0 * d0 + d1 * d1 + d2 * d2);
            hooked.motionX += d0 / d3 * 2.0;
            hooked.motionY += d1 / d3 / 2.0;
            hooked.motionZ += d2 / d3 * 2.0;
         }

         if (!this.worldObj.isRemote) {
            if (hooked != null) {
               if (this.ticksExisted % this.whipDamage.getBurnFrequency() == 0) {
                  hooked.hurtResistantTime = 0;
                  this.whipDamage.burnProfile.apply(hooked, SHHelper.filterDuplicate(caster), ModDamageSources.ELDRITCH_WHIP, false);
               }

               double d = 0.5;
               hooked.motionX *= d;
               hooked.motionZ *= d;
            }

            if (caster.isDead
               || !caster.isEntityAlive()
               || this.getDistanceSqToEntity(caster) > 1024.0
               || caster.getHeldItem() != null
               || Vars.SHIELD_BLOCKING.get(caster)) {
               this.setDead();
               return;
            }
         }

         if (hooked != null) {
            if (!hooked.isDead) {
               this.posX = hooked.posX;
               this.posY = hooked.boundingBox.minY + hooked.height / 2.0F;
               this.posZ = hooked.posZ;
               return;
            }

            this.targetContainer.set(null);
         }
      } else {
         super.setDead();
      }
   }

   public boolean writeToNBTOptional(CompoundTag nbt) {
      return this.getCaster() instanceof Player && super.writeToNBTOptional(nbt);
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      nbt.setTag("Target", this.targetContainer.writeToNBT(new CompoundTag()));
      if (nbt.hasKey("WhipDamage", 10)) {
         this.whipDamage.readEntityFromNBT(nbt.getCompoundTag("WhipDamage"));
      }

      if (nbt.hasKey("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (s.length() > 0) {
            this.setCasterUUID(s);
         }
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      this.targetContainer.readFromNBT(nbt.getCompoundTag("Target"));
      nbt.setTag("WhipDamage", this.whipDamage.writeEntityToNBT(new CompoundTag()));
      if (this.getCasterUUID() != null) {
         nbt.setString("OwnerUUID", this.getCasterUUID());
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (this.targetContainer.get() == null) {
         if (SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
            return;
         }

         if (mop.entityHit != null) {
            if (!this.worldObj.isRemote && mop.entityHit != this.casterEntity) {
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
            if (!this.worldObj.isRemote) {
               this.setDead();
            }
         }
      }
   }

   public void setDead() {
      if (this.whipPull == 0.0F) {
         this.whipPull += 0.25F;
      }
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }

      this.targetContainer.readSpawnData(buf);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getEntityId() : -1);
      this.targetContainer.writeSpawnData(buf);
   }
}
