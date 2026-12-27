// Port fiel de EntityTorchArrow (1.7.10): flecha tocha — coloca tocha no bloco cravado (abóbora acesa = lit pumpkin).
// NOTA (1.21.1): metadata 1.7 -> facing do estado atual; tocha sempre no chão (metadata 0 original).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.SoundType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class EntityTorchArrow extends EntityTrickArrow {
   public EntityTorchArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected String getParticleName() {
      return "smoke";
   }

   @Override
   protected void spawnTrailingParticles() {
      if (this.level().dimension() != ModDimensions.MOON) {
         float f = 0.03F;
         if (this.getRandom().nextFloat() < 0.5) {
            this.level()
               .addParticle(
                  ParticleTypes.SMOKE,
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
                  (this.getRandom().nextDouble() * 2.0 - 1.0) * f,
                  (this.getRandom().nextDouble() * 2.0 - 1.0) * f
               );
         } else {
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
   }

   @Override
   protected void onImpactEntity(EntityHitResult mop) {
   }

   @Override
   protected void onImpactBlock(BlockHitResult mop) {
      super.onImpactBlock(mop);
      if (this.getArrowId() > 0) {
         boolean moon = this.level().dimension() == ModDimensions.MOON;
         boolean flag = false;
         boolean flag1 = false;
         BlockPos pos = mop.getBlockPos();
         BlockState hitState = this.level().getBlockState(pos);
         if (!moon && hitState.is(Blocks.PUMPKIN)) {
            flag = true;
            flag1 = true;
         } else if (!hitState.isAir()) {
            boolean replaceable = hitState.canBeReplaced();
            if ((hitState.getBlock() != Blocks.SNOW_LAYER || this.level().getBlockState(pos).getValue(BlockStateProperties.LAYERS) >= 1) && !replaceable) {
               pos = pos.relative(mop.getDirection());
               BlockState targetState = this.level().getBlockState(pos);
               flag = targetState.isAir()
                  || targetState.is(Blocks.SNOW_LAYER) && targetState.getValue(BlockStateProperties.LAYERS) < 1
                  || targetState.canBeReplaced();
            } else {
               flag = true;
            }
         }

         if (flag && FiskServerUtils.canEntityEdit(this.getShooter(), pos.getX(), pos.getY(), pos.getZ(), mop.getDirection().get3DDataValue(), this.getArrowItem())) {
            if (!this.level().isClientSide()) {
               BlockState state;
               if (flag1) {
                  state = Blocks.LIT_PUMPKIN.defaultBlockState();
                  if (hitState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                     state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, hitState.getValue(BlockStateProperties.HORIZONTAL_FACING));
                  }
               } else {
                  state = (moon ? ModBlocks.torchUnlit : Blocks.TORCH).defaultBlockState();
               }

               SoundType soundType = state.getBlock().getSoundType(state, this.level(), pos, this);
               var placeSound = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(soundType.getPlaceSound()).value();
               this.level()
                  .playSound(null, pos, placeSound, SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
               this.level().setBlock(pos, state, 3);
            }

            this.setArrowId(0);
         }
      }
   }
}
