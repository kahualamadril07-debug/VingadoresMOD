// Port fiel de EntityPufferfishArrow (1.7.10): flecha baiacu — veneno ocasional, rebate em blocos.
// NOTA (1.21.1): "iconcrack_<item>_3" (partícula por nome removida) -> ItemParticleOption de PUFFERFISH.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityPufferfishArrow extends EntityTrickArrow {
   public EntityPufferfishArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causePufferfishDamage(this, entity);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.getRandom().nextFloat() < 0.33) {
         entityHit.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
      }
   }

   @Override
   protected void onImpactBlock(BlockHitResult mop) {
      Vec3 motion = this.getDeltaMovement();
      float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      boolean flag = true;
      if (velocity > 0.25F) {
         BlockState state = this.level().getBlockState(mop.getBlockPos());
         if (!state.isAir()) {
            state.onProjectileHit(this.level(), state, mop, this);
         }

         if (!state.getCollisionShape(this.level(), mop.getBlockPos()).isEmpty()
            && this.level().getBlockState(mop.getBlockPos().relative(mop.getDirection())).isAir()) {
            float f = 0.5F;
            net.minecraft.core.Direction dir = mop.getDirection();
            this.setDeltaMovement(
               motion.x * ((1 - Math.abs(dir.getStepX()) * 2) * f),
               motion.y * ((1 - Math.abs(dir.getStepY()) * 2) * f),
               motion.z * ((1 - Math.abs(dir.getStepZ()) * 2) * f)
            );
            this.arrowShake = 7;
            flag = false;
            float f1 = velocity * 0.125F;
            float f2 = velocity * 0.1F;
            ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.PUFFERFISH));

            for (int i = 0; i < 20; i++) {
               this.level()
                  .addParticle(
                     particle,
                     mop.getLocation().x + (this.getRandom().nextDouble() * 2.0 - 1.0) * f1,
                     mop.getLocation().y + (this.getRandom().nextDouble() * 2.0 - 1.0) * f1,
                     mop.getLocation().z + (this.getRandom().nextDouble() * 2.0 - 1.0) * f1,
                     (this.getRandom().nextDouble() * 2.0 - 1.0) * f2,
                     (this.getRandom().nextDouble() * 2.0 - 1.0) * f2,
                     (this.getRandom().nextDouble() * 2.0 - 1.0) * f2
                  );
            }
         }
      }

      if (!this.level().isClientSide()) {
         this.level().playSound(null, this.blockPosition(), SHSounds.ENTITY_ARROW_PUFFERFISH_FLOP.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F);
      }

      if (flag) {
         super.onImpactBlock(mop);
      }
   }
}
