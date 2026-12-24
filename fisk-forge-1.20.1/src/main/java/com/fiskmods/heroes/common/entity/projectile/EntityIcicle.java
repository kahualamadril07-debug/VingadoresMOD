package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.particle.TerrainParticle;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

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
      if (this.tickCount > 200) {
         this.discard();
      }
   }

   protected float getGravityVelocity() {
      return 0.025F;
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
         if (!this.level.isClientSide) {
            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.level.setEntityState(this, (byte)17);
               if (this.random.nextBoolean()) {
                  mop.entityHit.hurtResistantTime = 0;
               }

               this.damageProfile.apply(mop.entityHit, this.getThrower(), ModDamageSources.causeIcicleDamage(this, this.getThrower()), false);
            }

            this.discard();
         } else if (mop.typeOfHit == MovingObjectType.BLOCK) {
            this.posX = mop.hitVec.x;
            this.posY = mop.hitVec.y;
            this.posZ = mop.hitVec.z;
            this.handleHealthUpdate((byte)17);
         }

         this.playSound(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.random.nextFloat() * 0.1F);
      }
   }

   public void shatter() {
      this.playSound(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.random.nextFloat() * 0.1F);
      if (!this.level.isClientSide) {
         this.level.setEntityState(this, (byte)17);
         this.discard();
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.level.isClientSide) {
         for (int i = 0; i < 8; i++) {
            EntityFX fx = new EntityDiggingFX(
               this.level, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0, Blocks.ice, 0, 0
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
