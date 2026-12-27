// Port fiel de EntityPulseArrow (1.7.10): flecha pulso — alimenta blocos de energia (SHMapData.power).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.world.SHMapData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.joml.Vector3f;

public class EntityPulseArrow extends EntityTrickArrow {
   public EntityPulseArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected String getParticleName() {
      return "reddust";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.getRandom().nextFloat() < 0.5) {
         float f = 0.05F;
         this.level()
            .addParticle(
               new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F),
               this.getX() + (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               this.getY() + (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               this.getZ() + (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               0.0,
               0.0,
               0.0
            );
      }
   }

   @Override
   protected void onImpactEntity(EntityHitResult mop) {
   }

   @Override
   protected void onImpactBlock(BlockHitResult mop) {
      super.onImpactBlock(mop);
      if (!this.level().isClientSide()) {
         BlockState state = this.level().getBlockState(mop.getBlockPos());
         SHMapData.get(this.level()).power(this.level(), mop.getBlockPos().getX(), mop.getBlockPos().getY(), mop.getBlockPos().getZ(), mop.getDirection().get3DDataValue());
         this.level().sendBlockUpdated(mop.getBlockPos(), state, state, 3);
      }
   }
}
