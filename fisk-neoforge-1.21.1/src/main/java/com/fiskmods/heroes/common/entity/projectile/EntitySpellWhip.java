// Port fiel de EntitySpellWhip (1.7.10): chicote mágico que agarra e queima o alvo.
// NOTA (1.21.1): MessageHookEntity (rede F7) adiado — hook/hookWithNotify locais;
// func_70106_y (setDead) sobrescrito vira remove() adiando a remoção via whipPull;
// casterUUID via SynchedEntityData; spawn data via SynchedEntityData.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityContainer;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import com.fiskmods.heroes.util.SHHelper;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntitySpellWhip extends ThrowableItemProjectile {
   private static final EntityDataAccessor<String> CASTER_UUID = SynchedEntityData.defineId(EntitySpellWhip.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> TARGET_ID = SynchedEntityData.defineId(EntitySpellWhip.class, EntityDataSerializers.INT);

   private final EntityContainer<Entity> targetContainer = new EntityContainer<>(Entity.class, this);
   public LivingEntity casterEntity;
   public float stretch;
   public float prevStretch;
   public float whipPull;
   public float prevWhipPull;
   private WhipDamage whipDamage = new WhipDamage();

   public EntitySpellWhip(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
      this.noCulling = true;
   }

   // compatibilidade (chamadores 1.21)
   public EntitySpellWhip(Level level, LivingEntity entity, WhipDamage damage) {
      this(com.fiskmods.heroes.common.entity.SHEntities.SPELL_WHIP.get(), level);
      this.initWhip(entity, damage);
   }

   public void initWhip(LivingEntity entity, WhipDamage damage) {
      this.setOwner(entity);
      this.setCaster(entity);
      this.whipDamage = damage;
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 2.5F, 1.0F);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CASTER_UUID, "");
      builder.define(TARGET_ID, -1);
   }

   public String getCasterUUID() {
      return this.entityData.get(CASTER_UUID);
   }

   public void setCasterUUID(String uuid) {
      this.entityData.set(CASTER_UUID, uuid == null ? "" : uuid);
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
         Entity found = this.level().getPlayerByUUID(uuid);
         if (found == null && this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            found = serverLevel.getEntity(uuid);
         }
         return this.casterEntity = found instanceof LivingEntity living ? living : null;
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public Entity getTarget() {
      if (this.targetContainer.get() == null && this.entityData.get(TARGET_ID) >= 0) {
         this.targetContainer.setEntityId(this.entityData.get(TARGET_ID));
      }
      return this.targetContainer.get();
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.025F;
   }

   // fiel: hook (MessageHookEntity.IHookingEntity) — local no port (rede F7)
   public void hook(Entity entity) {
      this.targetContainer.set(entity);
      if (entity != null) {
         this.entityData.set(TARGET_ID, entity.getId());
      }
   }

   public void hookWithNotify(Entity entity) {
      this.hook(entity);
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      this.prevStretch = this.stretch;
      this.prevWhipPull = this.whipPull;
      LivingEntity caster = this.getCaster();
      Entity hooked = this.targetContainer.get();
      if (hooked != null && this.stretch < 1.0F) {
         this.stretch += 0.5F;
      }

      if (!(this.whipPull >= 1.0F) && caster != null) {
         if (this.whipPull > 0.0F || caster.isUsingItem() && this.tickCount > 10) {
            this.whipPull += 0.25F;
         }

         if (caster.swinging && caster.swingTime == 0 && hooked != null) {
            double d0 = caster.getX() - this.getX();
            double d1 = caster.getY() - this.getY();
            double d2 = caster.getZ() - this.getZ();
            double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
            Vec3 motion = hooked.getDeltaMovement();
            hooked.setDeltaMovement(motion.x + d0 / d3 * 2.0, motion.y + d1 / d3 / 2.0, motion.z + d2 / d3 * 2.0);
         }

         if (!this.level().isClientSide()) {
            if (hooked != null) {
               if (this.tickCount % this.whipDamage.getBurnFrequency() == 0) {
                  hooked.invulnerableTime = 0;
                  this.whipDamage.burnProfile.apply(hooked, SHHelper.filterDuplicate(caster), ModDamageSources.ELDRITCH_WHIP.apply(caster), false);
               }

               Vec3 motion = hooked.getDeltaMovement();
               hooked.setDeltaMovement(motion.x * 0.5, motion.y, motion.z * 0.5);
            }

            if (caster.isDeadOrDying()
               || !caster.isAlive()
               || this.distanceToSqr(caster) > 1024.0
               || caster.getUseItem() != null && !caster.getUseItem().isEmpty()
               || Vars.SHIELD_BLOCKING.get(caster)) {
               this.discard();
               return;
            }
         }

         if (hooked != null) {
            if (!hooked.isRemoved()) {
               this.setPos(hooked.getX(), hooked.getY() + hooked.getBbHeight() / 2.0F, hooked.getZ());
               return;
            }

            this.targetContainer.set(null);
         }
      } else {
         super.discard();
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.put("Target", this.targetContainer.writeToNBT(new CompoundTag()));
      compound.put("WhipDamage", this.whipDamage.writeEntityToNBT(new CompoundTag()));
      if (!this.getCasterUUID().isEmpty()) {
         compound.putString("OwnerUUID", this.getCasterUUID());
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.targetContainer.readFromNBT(compound.getCompound("Target"));
      if (compound.contains("WhipDamage", 10)) {
         this.whipDamage.readEntityFromNBT(compound.getCompound("WhipDamage"));
      }

      String s = compound.getString("OwnerUUID");
      if (!s.isEmpty()) {
         this.setCasterUUID(s);
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (this.targetContainer.get() == null) {
         if (result instanceof EntityHitResult entityHit) {
            Entity hit = entityHit.getEntity();
            if (!this.level().isClientSide() && hit != this.casterEntity) {
               if (hit instanceof EntitySpellDuplicate duplicate) {
                  if (duplicate.isOwner(this.casterEntity)) {
                     return;
                  }

                  if ((Entity) this.casterEntity instanceof EntitySpellDuplicate casterDuplicate && casterDuplicate.isOwner(duplicate.getOwner())) {
                     return;
                  }
               } else if ((Entity) this.casterEntity instanceof EntitySpellDuplicate casterDuplicate && casterDuplicate.isOwner(hit)) {
                  return;
               }

               this.hookWithNotify(hit);
               this.whipDamage.damageProfile.apply(hit, SHHelper.filterDuplicate(this.casterEntity), ModDamageSources.ELDRITCH_WHIP.apply(this.casterEntity), false);
            }
         } else if (result instanceof BlockHitResult) {
            this.setDeltaMovement(0.0, 0.0, 0.0);
            if (!this.level().isClientSide()) {
               this.discard();
            }
         }
      }
   }

   // fiel: func_70106_y sobrescrito — adia a remoção incrementando whipPull
   @Override
   public void remove(RemovalReason reason) {
      if (this.whipPull == 0.0F) {
         this.whipPull += 0.25F;
         return;
      }

      super.remove(reason);
   }
}
