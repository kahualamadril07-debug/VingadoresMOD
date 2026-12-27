// Port fiel de EntityIcicle (1.7.10): projétil de gelo que se estilhaça no impacto.
// NOTA (1.21.1): func_70103_a(byte) -> handleEntityEvent; DiggingFX vira BlockParticleOption
// (PACKED_ICE, SRG field_150432_aD).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EntityIcicle extends ThrowableItemProjectile implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.ICICLE;

   public EntityIcicle(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   // compatibilidade (chamadores 1.21)
   public EntityIcicle(Level level, LivingEntity entity, DamageProfile profile) {
      this(com.fiskmods.heroes.common.entity.SHEntities.ICICLE.get(), level);
      this.initIcicle(entity, profile);
   }

   public void initIcicle(LivingEntity entity, DamageProfile profile) {
      this.setOwner(entity);
      if (profile != null) {
         this.damageProfile = profile;
      }
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 4.0F, 1.0F);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.025F;
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      if (this.tickCount > 200) {
         this.discard();
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         if (!this.level().isClientSide()) {
            if (result instanceof EntityHitResult entityHit) {
               this.level().broadcastEntityEvent(this, (byte)17);
               if (this.getRandom().nextBoolean()) {
                  entityHit.getEntity().invulnerableTime = 0;
               }

               this.damageProfile.apply(entityHit.getEntity(), this.getOwner(), ModDamageSources.causeIcicleDamage(this, this.getOwner()), false);
            }

            this.discard();
         } else if (result instanceof BlockHitResult) {
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            this.handleEntityEvent((byte)17);
         }

         this.level()
            .playSound(null, this.blockPosition(), SHSounds.ENTITY_ICICLE_IMPACT.getEvent(), SoundSource.PLAYERS, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.1F);
      }
   }

   public void shatter() {
      this.level()
         .playSound(null, this.blockPosition(), SHSounds.ENTITY_ICICLE_IMPACT.getEvent(), SoundSource.PLAYERS, 1.0F, 0.9F + this.getRandom().nextFloat() * 0.1F);
      if (!this.level().isClientSide()) {
         this.level().broadcastEntityEvent(this, (byte)17);
         this.discard();
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte b) {
      if (b == 17 && this.level().isClientSide()) {
         for (int i = 0; i < 8; i++) {
            this.level()
               .addParticle(
                  new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  0.0,
                  0.0,
                  0.0
               );
         }
      }

      super.handleEntityEvent(b);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return false;
   }
}
