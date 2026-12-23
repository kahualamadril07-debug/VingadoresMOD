package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.world.SHMapData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityPulseArrow extends EntityTrickArrow {
   public EntityPulseArrow(Level world) {
      super(world);
   }

   public EntityPulseArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityPulseArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityPulseArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "reddust";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.rand.nextFloat() < 0.5) {
         float f = 0.05F;
         this.worldObj
            .spawnParticle(
               this.getParticleName(),
               this.posX + (this.rand.nextDouble() * 2.0 - 1.0) * f,
               this.posY + (this.rand.nextDouble() * 2.0 - 1.0) * f,
               this.posZ + (this.rand.nextDouble() * 2.0 - 1.0) * f,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      if (!this.worldObj.isRemote) {
         Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         SHMapData.get(this.worldObj).power(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
         this.worldObj.notifyBlockOfNeighborChange(mop.blockX, mop.blockY, mop.blockZ, block);
         this.worldObj.markAndNotifyBlock(mop.blockX, mop.blockY, mop.blockZ, null, block, block, 3);
      }
   }
}
