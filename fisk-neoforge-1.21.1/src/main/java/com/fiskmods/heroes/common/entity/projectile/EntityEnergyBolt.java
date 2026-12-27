// Port fiel de EntityEnergyBolt (1.7.10): raio de energia (scoped = dano de escopo).
// NOTA (1.21.1): spawn data (thrower/suit) via SynchedEntityData; cor do bolt (RenderPropEnergyBolt)
// client/ASM F7 (getColor omitido); name -> getName()/get(String).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityEnergyBolt extends ThrowableItemProjectile implements INonSolid {
   private static final EntityDataAccessor<Integer> THROWER_ID = SynchedEntityData.defineId(EntityEnergyBolt.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<String> SUIT_NAME = SynchedEntityData.defineId(EntityEnergyBolt.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Byte> EXPLOSIVE = SynchedEntityData.defineId(EntityEnergyBolt.class, EntityDataSerializers.BYTE);

   private LivingEntity thrower;
   private DamageProfile damageProfile = DamageProfiles.LASER_BOLT;
   public boolean scoped;
   public HeroIteration shooterSuit;

   public EntityEnergyBolt(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   // compatibilidade (chamadores 1.21): construtor com lançador
   public EntityEnergyBolt(Level level, LivingEntity entity, DamageProfile profile, HeroIteration iter, boolean scopeDamage) {
      this(com.fiskmods.heroes.common.entity.SHEntities.ENERGY_BOLT.get(), level);
      this.initBolt(entity, profile, iter, scopeDamage);
   }

   public void initBolt(LivingEntity entity, DamageProfile profile, HeroIteration iter, boolean scopeDamage) {
      this.noPhysics = true;
      this.setOwner(entity);
      this.damageProfile = profile;
      this.shooterSuit = iter;
      this.thrower = entity;
      this.entityData.set(THROWER_ID, entity.getId());
      this.entityData.set(SUIT_NAME, iter != null ? iter.getName() : "");
      this.entityData.set(EXPLOSIVE, (byte)0);
      float f1 = Vars.SCOPE_TIMER.get(entity).floatValue();
      if (scopeDamage && f1 > 0.0F) {
         this.scoped = true;
      }

      f1 = 1.0F - f1;
      if (f1 < 1.0F) {
         this.setPos(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
         this.setXRot(entity.getXRot());
         this.setYRot(entity.getYRot());
         double x = this.getX() - Mth.cos(entity.getYRot() * (float)Math.PI / 180.0F) * 0.16F * f1 - 0.0;
         double y2 = this.getY() - 0.1;
         double z = this.getZ() - Mth.sin(entity.getYRot() * (float)Math.PI / 180.0F) * 0.16F * f1 - 0.0;
         this.setPos(x, y2, z);
         this.setDeltaMovement(
            -Mth.sin(entity.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(entity.getXRot() * (float)Math.PI / 180.0F) * 0.4F,
            -Mth.sin((entity.getXRot()) * (float)Math.PI / 180.0F) * 0.4F,
            Mth.cos(entity.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(entity.getXRot() * (float)Math.PI / 180.0F) * 0.4F
         );
         this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 4.0F, f1);
      } else {
         this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 4.0F, 1.0F);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(THROWER_ID, -1);
      builder.define(SUIT_NAME, "");
      builder.define(EXPLOSIVE, (byte)0);
   }

   public DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public HeroIteration getShooterSuit() {
      if (this.shooterSuit == null && !this.entityData.get(SUIT_NAME).isEmpty()) {
         this.shooterSuit = HeroIteration.get(this.entityData.get(SUIT_NAME));
      }

      return this.shooterSuit;
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      if (this.tickCount > 120) {
         this.discard();
      }
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.001F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         if (!this.level().isClientSide() && result.getLocation() != null) {
            Entity hit = result instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
            if (hit != null && this.getThrower() != null) {
               hit.invulnerableTime = 0;
               this.damageProfile
                  .apply(
                     hit,
                     this.getThrower(),
                     ModDamageSources.causeLaserDamage(this, this.getThrower()),
                     Rule.DMGMULT_LASERBOLT.get(this.getThrower(), this.shooterSuit) * (this.scoped ? 1.6F : 1.0F),
                     false
                  );
            }
         }

         if (!this.isExplosive()) {
            Vec3 v = result.getLocation() != null ? result.getLocation() : this.position();
            float f = 0.05F;

            for (int i = 0; i < 8; i++) {
               this.level()
                  .addParticle(
                     ParticleTypes.SMOKE,
                     v.x,
                     v.y,
                     v.z,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f
                  );
            }
         } else if (!this.level().isClientSide()) {
            this.level().explode(this.getThrower(), this.getX(), this.getY(), this.getZ(), 1.25F, false, Level.ExplosionInteraction.MOB);
         }

         this.discard();
      }
   }

   public boolean isExplosive() {
      return this.entityData.get(EXPLOSIVE) > 0;
   }

   public void setExplosive(boolean explosive) {
      this.entityData.set(EXPLOSIVE, (byte)(explosive ? 1 : 0));
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.entityData.get(THROWER_ID) >= 0) {
         Entity found = this.level().getEntity(this.entityData.get(THROWER_ID));
         this.thrower = found instanceof LivingEntity living ? living : null;
      }

      if (this.thrower == null) {
         Entity owner = this.getOwner();
         this.thrower = owner instanceof LivingEntity living ? living : null;
      }

      return this.thrower;
   }
}
