package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.world.SHMapData;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityPulseArrow extends EntityTrickArrow {
   public EntityPulseArrow(World world) {
      super(world);
   }

   public EntityPulseArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityPulseArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityPulseArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "reddust";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.field_70146_Z.nextFloat() < 0.5) {
         float f = 0.05F;
         this.field_70170_p
            .func_72869_a(
               this.getParticleName(),
               this.field_70165_t + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               this.field_70163_u + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               this.field_70161_v + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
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
      if (!this.field_70170_p.field_72995_K) {
         Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
         SHMapData.get(this.field_70170_p).power(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, mop.field_72310_e);
         this.field_70170_p.func_147460_e(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, block);
         this.field_70170_p.markAndNotifyBlock(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, null, block, block, 3);
      }
   }
}
