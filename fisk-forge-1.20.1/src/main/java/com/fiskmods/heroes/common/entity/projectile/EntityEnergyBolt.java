package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyBolt;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityEnergyBolt extends ThrowableProjectile implements IEntityAdditionalSpawnData, INonSolid {
   private LivingEntity thrower;
   private DamageProfile damageProfile = DamageProfiles.LASER_BOLT;
   public boolean scoped;
   @SideOnly(Side.CLIENT)
   public Vec3 boltColor;
   public HeroIteration shooterSuit;

   public EntityEnergyBolt(Level world) {
      super(world);
   }

   public EntityEnergyBolt(Level world, LivingEntity entity, DamageProfile profile, HeroIteration iter, boolean scopeDamage) {
      super(world, entity);
      this.ignoreFrustumCheck = true;
      this.damageProfile = profile;
      this.shooterSuit = iter;
      this.thrower = entity;
      float f1 = Vars.SCOPE_TIMER.get(entity);
      if (scopeDamage && f1 > 0.0F) {
         this.scoped = true;
      }

      f1 = 1.0F - f1;
      if (f1 < 1.0F) {
         this.moveTo(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ(), entity.yRot, entity.xRot);
         this.posX = this.getX() - Mth.cos(this.yRot / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.getY() -= 0.1;
         this.posZ = this.getZ() - Mth.sin(this.yRot / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.setPos(this.getX(), this.getY(), this.getZ());
         float f = 0.4F;
         this.motionX = -Mth.sin(this.yRot / 180.0F * (float) Math.PI)
            * Mth.cos(this.xRot / 180.0F * (float) Math.PI)
            * f;
         this.motionZ = Mth.cos(this.yRot / 180.0F * (float) Math.PI)
            * Mth.cos(this.xRot / 180.0F * (float) Math.PI)
            * f;
         this.motionY = -Mth.sin((this.xRot + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
         this.setThrowableHeading(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, this.func_70182_d(), f1);
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.tickCount > 120) {
         this.discard();
      }
   }

   protected float getGravityVelocity() {
      return 0.001F;
   }

   protected float func_70182_d() {
      return 4.0F;
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         if (!this.level.isClientSide && mop.entityHit != null && this.getThrower() != null) {
            mop.entityHit.hurtResistantTime = 0;
            this.damageProfile
               .apply(
                  mop.entityHit,
                  this.getThrower(),
                  ModDamageSources.causeLaserDamage(this, this.getThrower()),
                  Rule.DMGMULT_LASERBOLT.get(this.getThrower(), this.shooterSuit) * (this.scoped ? 1.6F : 1.0F),
                  false
               );
         }

         if (!this.isExplosive()) {
            Vec3 v = mop.hitVec;
            float f = 0.05F;

            for (int i = 0; i < 8; i++) {
               this.level
                  .spawnParticle(
                     "smoke",
                     v.x,
                     v.y,
                     v.z,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f
                  );
            }
         } else if (!this.level.isClientSide) {
            this.level.explode(this.getThrower(), this.getX(), this.getY(), this.getZ(), 1.25F, false);
         }

         this.discard();
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(2, (byte)0);
   }

   public boolean isExplosive() {
      return this.entityData.getWatchableObjectByte(2) > 0;
   }

   public void setExplosive(boolean explosive) {
      this.entityData.updateObject(2, (byte)(explosive ? 1 : 0));
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getColor() {
      if (this.boltColor == null) {
         this.boltColor = AbstractRenderPropColor.get(this.shooterSuit, this.getThrower(), RenderPropEnergyBolt.class, (Vec3)null);
      }

      return this.boltColor == null ? SHRenderHelper.RED : this.boltColor;
   }

   public LivingEntity getThrower() {
      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.thrower = (LivingEntity)entity;
      }

      String s = ByteBufUtils.readUTF8String(buf);
      this.shooterSuit = s.isEmpty() ? null : HeroIteration.get(s);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.getId() : -1);
      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}
