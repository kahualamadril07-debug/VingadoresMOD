package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.world.SHMapData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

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
      if (this.random.nextFloat() < 0.5) {
         float f = 0.05F;
         this.level
            .spawnParticle(
               this.getParticleName(),
               this.getX() + (this.random.nextDouble() * 2.0 - 1.0) * f,
               this.getY() + (this.random.nextDouble() * 2.0 - 1.0) * f,
               this.getZ() + (this.random.nextDouble() * 2.0 - 1.0) * f,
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
      if (!this.level.isClientSide) {
         Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
         SHMapData.get(this.level).power(this.level, mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
         this.level.notifyBlockOfNeighborChange(mop.blockX, mop.blockY, mop.blockZ, block);
         this.level.markAndNotifyBlock(mop.blockX, mop.blockY, mop.blockZ, null, block, block, 3);
      }
   }
}
