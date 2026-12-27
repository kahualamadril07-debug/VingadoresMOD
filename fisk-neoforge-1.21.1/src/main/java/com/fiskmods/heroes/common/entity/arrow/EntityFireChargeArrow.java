// Port fiel de EntityFireChargeArrow (1.7.10): flecha carga de fogo — queima ao acertar + acende bloco.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class EntityFireChargeArrow extends EntityTrickArrow {
   public EntityFireChargeArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected String getParticleName() {
      return "flame";
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;

      for (int i = 0; i < 2; i++) {
         this.level()
            .addParticle(
               ParticleTypes.FLAME,
               this.getX(),
               this.getY(),
               this.getZ(),
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
               (this.getRandom().nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   @Override
   public boolean isOnFire() {
      return true;
   }

   @Override
   protected boolean isBurningInternal() {
      return false;
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      SHHelper.ignite(entityHit, 5);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactBlock(BlockHitResult mop) {
      super.onImpactBlock(mop);
      if (this.getArrowId() > 0) {
         BlockPos hitPos = mop.getBlockPos();
         BlockPos pos = hitPos.relative(mop.getDirection());
         BlockState state = this.level().getBlockState(pos);
         if (GriefRules.FIRECHARGEARROW.get()
            && state.isAir()
            && FiskServerUtils.canEntityEdit(this.getShooter(), pos.getX(), pos.getY(), pos.getZ(), mop.getDirection().get3DDataValue(), this.getArrowItem())) {
            if (!this.level().isClientSide()) {
               this.level()
                  .playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, this.getRandom().nextFloat() * 0.4F + 0.8F);
               this.level().setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
            }

            this.setArrowId(0);
         }
      }
   }
}
