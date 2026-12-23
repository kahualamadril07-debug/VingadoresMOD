package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;

public class EntityIcicle extends ThrowableProjectile implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.ICICLE;

   public EntityIcicle(Level world) {
      super(world);
   }

   public EntityIcicle(Level world, LivingEntity entity, DamageProfile profile) {
      super(world, entity);
      this.damageProfile = profile;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 200) {
         this.setDead();
      }
   }

   protected float getGravityVelocity() {
      return 0.025F;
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
         if (!this.worldObj.isRemote) {
            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.worldObj.setEntityState(this, (byte)17);
               if (this.rand.nextBoolean()) {
                  mop.entityHit.hurtResistantTime = 0;
               }

               this.damageProfile.apply(mop.entityHit, this.getThrower(), ModDamageSources.causeIcicleDamage(this, this.getThrower()), false);
            }

            this.setDead();
         } else if (mop.typeOfHit == MovingObjectType.BLOCK) {
            this.posX = mop.hitVec.xCoord;
            this.posY = mop.hitVec.yCoord;
            this.posZ = mop.hitVec.zCoord;
            this.handleHealthUpdate((byte)17);
         }

         this.playSound(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.rand.nextFloat() * 0.1F);
      }
   }

   public void shatter() {
      this.playSound(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.rand.nextFloat() * 0.1F);
      if (!this.worldObj.isRemote) {
         this.worldObj.setEntityState(this, (byte)17);
         this.setDead();
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.worldObj.isRemote) {
         for (int i = 0; i < 8; i++) {
            EntityFX fx = new EntityDiggingFX(
               this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, Blocks.ice, 0, 0
            );
            fx.setRBGColorF(1.0F, 1.0F, 1.0F);
            SHParticlesClient.spawnParticleClient(fx, 16.0);
         }
      }

      super.handleHealthUpdate(b);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return false;
   }
}
