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
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;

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

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.blastRadius = nbt.getFloat("BlastRadius");
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setFloat("BlastRadius", this.blastRadius);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted > 1200) {
         this.setDead();
      }

      if (this.worldObj.isRemote) {
         float f = 0.1F;
         float spread = 0.2F;

         for (int i = 0; i < 2; i++) {
            SHParticleType.FLAME_BALL
               .spawn(
                  this.prevPosX + (this.rand.nextFloat() - 0.5F) * f,
                  this.prevPosY + (this.rand.nextFloat() - 0.5F) * f,
                  this.prevPosZ + (this.rand.nextFloat() - 0.5F) * f,
                  (this.rand.nextFloat() - 0.5F) * spread,
                  (this.rand.nextFloat() - 0.5F) * spread,
                  (this.rand.nextFloat() - 0.5F) * spread
               );
            SHParticleType.BIG_SMOKE
               .spawn(
                  this.prevPosX + (this.rand.nextFloat() - 0.5F) * f,
                  this.prevPosY + (this.rand.nextFloat() - 0.5F) * f,
                  this.prevPosZ + (this.rand.nextFloat() - 0.5F) * f,
                  (this.rand.nextFloat() - 0.5F) * spread,
                  (this.rand.nextFloat() - 0.5F) * spread,
                  (this.rand.nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         Vec3 v = mop.hitVec;
         if (v == null) {
            v = Vectors.centerOf(this);
         }

         if (!this.worldObj.isRemote) {
            float dmg = this.damageProfile.damage();
            if (mop.entityHit != null) {
               this.damageProfile.apply(mop.entityHit, this.getThrower(), ModDamageSources.causeFireballDamage(this, this.getThrower()), false);
            }

            int r = Mth.ceiling_double_int(this.blastRadius);
            int x = Mth.floor_double(v.xCoord);
            int y = Mth.floor_double(v.yCoord);
            int z = Mth.floor_double(v.zCoord);

            for (int x1 = -r; x1 <= r; x1++) {
               for (int y1 = -r; y1 <= r; y1++) {
                  for (int z1 = -r; z1 <= r; z1++) {
                     if (v.squareDistanceTo(x + x1 + 0.5, y + y1 + 0.5, z + z1 + 0.5) < this.blastRadius * this.blastRadius) {
                        Block block = this.worldObj.getBlock(x + x1, y + y1, z + z1);
                        if (block == ModBlocks.iceLayer) {
                           this.worldObj.setBlockToAir(x + x1, y + y1, z + z1);
                        }
                     }
                  }
               }
            }

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.worldObj, v.xCoord, v.yCoord, v.zCoord, this.blastRadius)) {
               if (entity != this.getThrower() && entity != mop.entityHit) {
                  float f = FiskMath.getScaledDistance(v, Vectors.centerOf(entity), this.blastRadius);
                  this.damageProfile
                     .apply(entity, this.getThrower(), ModDamageSources.causeFireballDamage(this, this.getThrower()), Math.max(dmg * f, 1.0F) / dmg, false);
               }
            }

            if (mop.typeOfHit == MovingObjectType.ENTITY) {
               this.worldObj.setEntityState(this, (byte)17);
            }

            this.setDead();
         } else {
            this.posX = v.xCoord;
            this.posY = v.yCoord;
            this.posZ = v.zCoord;
            this.handleHealthUpdate((byte)17);
         }

         this.playSound(SHSounds.ENTITY_FIREBALL_EXPLODE.toString(), 1.5F, 0.9F);
      }
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.worldObj.isRemote) {
         float spread = 1.5F;
         float spread1 = 0.5F;

         for (int i = 0; i < 60; i++) {
            SHParticleType.SHORT_FLAME
               .spawn(
                  this.posX + (this.rand.nextFloat() - 0.5F) * spread,
                  this.posY + (this.rand.nextFloat() - 0.5F) * spread,
                  this.posZ + (this.rand.nextFloat() - 0.5F) * spread,
                  (this.rand.nextFloat() - 0.5F) * spread1,
                  (this.rand.nextFloat() - 0.5F) * spread1,
                  (this.rand.nextFloat() - 0.5F) * spread1
               );
         }

         this.worldObj.spawnParticle("largeexplode", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
      }

      super.handleHealthUpdate(b);
   }
}
