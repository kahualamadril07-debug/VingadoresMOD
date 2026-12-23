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
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
         this.setLocationAndAngles(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, entity.rotationYaw, entity.rotationPitch);
         this.posX = this.posX - Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.posY -= 0.1;
         this.posZ = this.posZ - Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F * f1;
         this.setPosition(this.posX, this.posY, this.posZ);
         float f = 0.4F;
         this.motionX = -Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI)
            * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI)
            * f;
         this.motionZ = Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI)
            * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI)
            * f;
         this.motionY = -Mth.sin((this.rotationPitch + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
         this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.func_70182_d(), f1);
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 120) {
         this.setDead();
      }
   }

   protected float getGravityVelocity() {
      return 0.001F;
   }

   protected float func_70182_d() {
      return 4.0F;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         if (!this.worldObj.isRemote && mop.entityHit != null && this.getThrower() != null) {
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
               this.worldObj
                  .spawnParticle(
                     "smoke",
                     v.xCoord,
                     v.yCoord,
                     v.zCoord,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f,
                     (Math.random() * 2.0 - 1.0) * f
                  );
            }
         } else if (!this.worldObj.isRemote) {
            this.worldObj.createExplosion(this.getThrower(), this.posX, this.posY, this.posZ, 1.25F, false);
         }

         this.setDead();
      }
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(2, (byte)0);
   }

   public boolean isExplosive() {
      return this.dataWatcher.getWatchableObjectByte(2) > 0;
   }

   public void setExplosive(boolean explosive) {
      this.dataWatcher.updateObject(2, (byte)(explosive ? 1 : 0));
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
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.thrower = (LivingEntity)entity;
      }

      String s = ByteBufUtils.readUTF8String(buf);
      this.shooterSuit = s.isEmpty() ? null : HeroIteration.get(s);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.getEntityId() : -1);
      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}
