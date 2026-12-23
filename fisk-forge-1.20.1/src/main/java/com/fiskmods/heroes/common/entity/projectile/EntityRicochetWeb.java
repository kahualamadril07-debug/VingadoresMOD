package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;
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
   protected void entityInit() {
      this.dataWatcher.addObject(2, (byte)0);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      if (this.dataWatcher.getWatchableObjectByte(2) > 0) {
         super.onImpactBlock(mop);
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         if (block.getMaterial() != Material.air) {
            block.onEntityCollidedWithBlock(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, this);
         }

         if (block.getCollisionBoundingBoxFromPool(this.worldObj, mop.blockX, mop.blockY, mop.blockZ) != null
            && this.worldObj.isAirBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            float f = 0.6F;
            this.motionX = this.motionX * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.motionY = this.motionY * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.motionZ = this.motionZ * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.posX = mop.hitVec.xCoord;
            this.posY = mop.hitVec.yCoord;
            this.posZ = mop.hitVec.zCoord;
            this.arrowShake = 7;
            if (!this.worldObj.isRemote) {
               this.dataWatcher.updateObject(2, (byte)1);
            } else {
               this.doParticles();
            }
         }

         this.playSound(SHSounds.ENTITY_WEB_BOUNCE.toString(), 1.0F, 0.75F + this.rand.nextFloat() * 0.5F);
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles() {
      for (int i = 0; i < 4; i++) {
         EntityFX fx = new EntityDiggingFX(
            this.worldObj, this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0, Blocks.web, 0, 0
         );
         fx.setRBGColorF(1.0F, 1.0F, 1.0F);
         SHParticlesClient.spawnParticleClient(fx, 24.0);
      }
   }
}
