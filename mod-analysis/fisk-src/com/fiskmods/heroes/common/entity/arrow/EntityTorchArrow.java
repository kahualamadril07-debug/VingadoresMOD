package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityTorchArrow extends EntityTrickArrow {
   public EntityTorchArrow(World world) {
      super(world);
   }

   public EntityTorchArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityTorchArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityTorchArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "smoke";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.field_71093_bK != ModDimensions.MOON_ID) {
         float f = 0.03F;
         if (this.field_70146_Z.nextFloat() < 0.5) {
            this.field_70170_p
               .func_72869_a(
                  this.getParticleName(),
                  this.field_70165_t,
                  this.field_70163_u,
                  this.field_70161_v,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f
               );
         } else {
            this.field_70170_p
               .func_72869_a(
                  "flame",
                  this.field_70165_t,
                  this.field_70163_u,
                  this.field_70161_v,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
                  (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f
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
         ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
         boolean moon = this.field_71093_bK == ModDimensions.MOON_ID;
         boolean flag = false;
         boolean flag1 = false;
         int x = mop.field_72311_b;
         int y = mop.field_72312_c;
         int z = mop.field_72309_d;
         if (!moon && this.field_70170_p.func_147439_a(x, y, z) == Blocks.field_150423_aK) {
            flag = true;
            flag1 = true;
         } else if (!this.field_70170_p.func_147437_c(x, y, z)) {
            Block block = this.field_70170_p.func_147439_a(x, y, z);
            if ((block != Blocks.field_150431_aC || (this.field_70170_p.func_72805_g(x, y, z) & 7) >= 1) && !block.isReplaceable(this.field_70170_p, x, y, z)) {
               x += dir.offsetX;
               y += dir.offsetY;
               z += dir.offsetZ;
               block = this.field_70170_p.func_147439_a(x, y, z);
               flag = this.field_70170_p.func_147437_c(x, y, z)
                  || block == Blocks.field_150431_aC && (this.field_70170_p.func_72805_g(x, y, z) & 7) < 1
                  || block.isReplaceable(this.field_70170_p, x, y, z);
            } else {
               flag = true;
            }
         }

         if (flag && FiskServerUtils.canEntityEdit(this.getShooter(), x, y, z, mop.field_72310_e, this.getArrowItem())) {
            if (!this.field_70170_p.field_72995_K) {
               Block block = moon ? ModBlocks.torchUnlit : Blocks.field_150478_aa;
               int metadata = 0;
               if (flag1) {
                  block = Blocks.field_150428_aP;
                  metadata = this.field_70170_p.func_72805_g(x, y, z);
               }

               this.field_70170_p
                  .func_72908_a(
                     x + 0.5,
                     y + 0.5,
                     z + 0.5,
                     block.field_149762_H.func_150496_b(),
                     (block.field_149762_H.func_150497_c() + 1.0F) / 2.0F,
                     block.field_149762_H.func_150494_d() * 0.8F
                  );
               this.field_70170_p.func_147465_d(x, y, z, block, metadata, 3);
            }

            this.setArrowId(0);
         }
      }
   }
}
