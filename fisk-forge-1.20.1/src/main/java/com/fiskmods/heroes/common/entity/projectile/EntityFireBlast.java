package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

public class EntityFireBlast extends ThrowableProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.FIREBALL;
   private float blastRadius;

   public EntityFireBlast(Level world) {
      super(world);
   }

   public EntityFireBlast(Level world, LivingEntity entity, DamageProfile profile, float radius) {
      super(world, entity);
      this.damageProfile = profile;
      this.blastRadius = radius;
   }

   protected float getGravityVelocity() {
      return 0.01F;
   }

   protected float func_70182_d() {
      return 1.5F;
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.blastRadius = nbt.getFloat("BlastRadius");
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putFloat("BlastRadius", this.blastRadius);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.tickCount > 1200) {
         this.discard();
      }

      if (this.level.isClientSide) {
         float f = 0.1F;
         float spread = 0.2F;

         for (int i = 0; i < 2; i++) {
            SHParticleType.FLAME_BALL
               .spawn(
                  this.xo + (this.random.nextFloat() - 0.5F) * f,
                  this.yo + (this.random.nextFloat() - 0.5F) * f,
                  this.zo + (this.random.nextFloat() - 0.5F) * f,
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread
               );
            SHParticleType.BIG_SMOKE
               .spawn(
                  this.xo + (this.random.nextFloat() - 0.5F) * f,
                  this.yo + (this.random.nextFloat() - 0.5F) * f,
                  this.zo + (this.random.nextFloat() - 0.5F) * f,
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         Vec3 v = mop.hitVec;
         if (v == null) {
            v = Vectors.centerOf(this);
         }

         if (!this.level.isClientSide) {
            float dmg = this.damageProfile.damage();
            if (mop.entityHit != null) {
               this.damageProfile.apply(mop.entityHit, this.getThrower(), ModDamageSources.causeFireballDamage(this, this.getThrower()), false);
            }

            int r = Mth.ceil(this.blastRadius);
            int x = Mth.floor(v.x);
            int y = Mth.floor(v.y);
            int z = Mth.floor(v.z);

            for (int x1 = -r; x1 <= r; x1++) {
               for (int y1 = -r; y1 <= r; y1++) {
                  for (int z1 = -r; z1 <= r; z1++) {
                     if (v.distanceToSqr(x + x1 + 0.5, y + y1 + 0.5, z + z1 + 0.5) < this.blastRadius * this.blastRadius) {
                        Block block = this.level.getBlockState(x + x1, y + y1, z + z1);
                        if (block == ModBlocks.iceLayer) {
                           this.level.removeBlock(x + x1, y + y1, z + z1);
                        }
                     }
                  }
               }
            }

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.level, v.x, v.y, v.z, this.blastRadius)) {
               if (entity != this.getThrower() && entity != mop.entityHit) {
                  float f = FiskMath.getScaledDistance(v, Vectors.centerOf(entity), this.blastRadius);
                  this.damageProfile
                     .apply(entity, this.getThrower(), ModDamageSources.causeFireballDamage(this, this.getThrower()), Math.max(dmg * f, 1.0F) / dmg, false);
               }
            }

            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.level.setEntityState(this, (byte)17);
            }

            this.discard();
         } else {
            this.posX = v.x;
            this.posY = v.y;
            this.posZ = v.z;
            this.handleHealthUpdate((byte)17);
         }

         this.playSound(SHSounds.ENTITY_FIREBALL_EXPLODE.toString(), 1.5F, 0.9F);
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.level.isClientSide) {
         float spread = 1.5F;
         float spread1 = 0.5F;

         for (int i = 0; i < 60; i++) {
            SHParticleType.SHORT_FLAME
               .spawn(
                  this.getX() + (this.random.nextFloat() - 0.5F) * spread,
                  this.getY() + (this.random.nextFloat() - 0.5F) * spread,
                  this.getZ() + (this.random.nextFloat() - 0.5F) * spread,
                  (this.random.nextFloat() - 0.5F) * spread1,
                  (this.random.nextFloat() - 0.5F) * spread1,
                  (this.random.nextFloat() - 0.5F) * spread1
               );
         }

         this.level.spawnParticle("largeexplode", this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }

      super.handleHealthUpdate(b);
   }
}
