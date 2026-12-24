package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.client.particle.TerrainParticle;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityRicochetWeb extends AbstractEntityWeb {
   public EntityRicochetWeb(Level world) {
      super(world);
   }

   public EntityRicochetWeb(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityRicochetWeb(Level world, LivingEntity shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }

   @Override
   public float getVelocityFactor() {
      return 6.0F;
   }

   @Override
   protected void defineSynchedData() {
      this.entityData.addObject(2, (byte)0);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      if (this.entityData.getWatchableObjectByte(2) > 0) {
         super.onImpactBlock(mop);
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
         if (block.defaultBlockState() != Material.air) {
            block.entityInside(this.level, mop.blockX, mop.blockY, mop.blockZ, this);
         }

         if (block.getCollisionShape(this.level, mop.blockX, mop.blockY, mop.blockZ) != null
            && this.level.isEmptyBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            float f = 0.6F;
            this.motionX = this.getDeltaMovement().x * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.motionY = this.getDeltaMovement().y * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.motionZ = this.getDeltaMovement().z * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.posX = mop.hitVec.x;
            this.posY = mop.hitVec.y;
            this.posZ = mop.hitVec.z;
            this.arrowShake = 7;
            if (!this.level.isClientSide) {
               this.entityData.updateObject(2, (byte)1);
            } else {
               this.doParticles();
            }
         }

         this.playSound(SHSounds.ENTITY_WEB_BOUNCE.toString(), 1.0F, 0.75F + this.random.nextFloat() * 0.5F);
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles() {
      for (int i = 0; i < 4; i++) {
         EntityFX fx = new EntityDiggingFX(
            this.level, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0, Blocks.web, 0, 0
         );
         fx.setRBGColorF(1.0F, 1.0F, 1.0F);
         SHParticlesClient.spawnParticleClient(fx, 24.0);
      }
   }
}
