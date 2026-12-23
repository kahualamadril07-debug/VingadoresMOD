package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityTorchArrow extends EntityTrickArrow {
   public EntityTorchArrow(Level world) {
      super(world);
   }

   public EntityTorchArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityTorchArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityTorchArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "smoke";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.dimension != ModDimensions.MOON_ID) {
         float f = 0.03F;
         if (this.random.nextFloat() < 0.5) {
            this.level
               .spawnParticle(
                  this.getParticleName(),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.random.nextDouble() * 2.0 - 1.0) * f,
                  (this.random.nextDouble() * 2.0 - 1.0) * f,
                  (this.random.nextDouble() * 2.0 - 1.0) * f
               );
         } else {
            this.level
               .spawnParticle(
                  "flame",
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.random.nextDouble() * 2.0 - 1.0) * f,
                  (this.random.nextDouble() * 2.0 - 1.0) * f,
                  (this.random.nextDouble() * 2.0 - 1.0) * f
               );
         }
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      if (this.getArrowId() > 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         boolean moon = this.dimension == ModDimensions.MOON_ID;
         boolean flag = false;
         boolean flag1 = false;
         int x = mop.blockX;
         int y = mop.blockY;
         int z = mop.blockZ;
         if (!moon && this.level.getBlockState(x, y, z) == Blocks.pumpkin) {
            flag = true;
            flag1 = true;
         } else if (!this.level.isEmptyBlock(x, y, z)) {
            Block block = this.level.getBlockState(x, y, z);
            if ((block != Blocks.snow_layer || (this.level.getBlockMetadata(x, y, z) & 7) >= 1) && !block.canBeReplaced(this.level, x, y, z)) {
               x += dir.offsetX;
               y += dir.offsetY;
               z += dir.offsetZ;
               block = this.level.getBlockState(x, y, z);
               flag = this.level.isEmptyBlock(x, y, z)
                  || block == Blocks.snow_layer && (this.level.getBlockMetadata(x, y, z) & 7) < 1
                  || block.canBeReplaced(this.level, x, y, z);
            } else {
               flag = true;
            }
         }

         if (flag && FiskServerUtils.canEntityEdit(this.getShooter(), x, y, z, mop.sideHit, this.getArrowItem())) {
            if (!this.level.isClientSide) {
               Block block = moon ? ModBlocks.torchUnlit : Blocks.torch;
               int metadata = 0;
               if (flag1) {
                  block = Blocks.lit_pumpkin;
                  metadata = this.level.getBlockMetadata(x, y, z);
               }

               this.level
                  .playSound(
                     x + 0.5,
                     y + 0.5,
                     z + 0.5,
                     block.stepSound.getPlaceSound(),
                     (block.stepSound.getVolume() + 1.0F) / 2.0F,
                     block.stepSound.getFrequency() * 0.8F
                  );
               this.level.setBlock(x, y, z, block, metadata, 3);
            }

            this.setArrowId(0);
         }
      }
   }
}
