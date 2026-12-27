// Port fiel de EntityRicochetWeb (1.7.10): teia que ricocheteia uma vez nas paredes.
// NOTA (1.21.1): watcher byte 2 vira SynchedEntityData; DiggingFX vira BlockParticleOption.
package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EntityRicochetWeb extends AbstractEntityWeb {
   private static final EntityDataAccessor<Byte> BOUNCED = SynchedEntityData.defineId(EntityRicochetWeb.class, EntityDataSerializers.BYTE);

   public EntityRicochetWeb(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(BOUNCED, (byte)0);
   }

   @Override
   public float getVelocityFactor() {
      return 6.0F;
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      if (this.entityData.get(BOUNCED) > 0) {
         super.onHitBlock(result);
      } else {
         Direction dir = result.getDirection();
         BlockPos pos = result.getBlockPos();
         BlockState state = this.level().getBlockState(pos);
         if (!state.isAir()) {
            state.getBlock().onProjectileHit(this.level(), state, result, this);
         }

         BlockPos next = pos.relative(dir);
         if (!state.getCollisionShape(this.level(), pos).isEmpty() && this.level().isEmptyBlock(next)) {
            float f = 0.6F;
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(
               motion.x * ((1 - Math.abs(dir.getStepX()) * 2) * f),
               motion.y * ((1 - Math.abs(dir.getStepY()) * 2) * f),
               motion.z * ((1 - Math.abs(dir.getStepZ()) * 2) * f)
            );
            Vec3 hit = result.getLocation();
            this.setPos(hit.x, hit.y, hit.z);
            this.shake = 7;
            if (!this.level().isClientSide()) {
               this.entityData.set(BOUNCED, (byte)1);
            } else {
               this.doParticles(state);
            }
         }
      }

      this.level()
         .playSound(null, this.blockPosition(), com.fiskmods.heroes.client.sound.SHSounds.ENTITY_WEB_BOUNCE.getEvent(), SoundSource.PLAYERS, 1.0F, 0.75F + this.getRandom().nextFloat() * 0.5F);
   }

   @OnlyIn(Dist.CLIENT)
   private void doParticles(BlockState state) {
      for (int i = 0; i < 4; i++) {
         this.level()
            .addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state), this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }
}
