// Port fiel de EntityFireBlast (1.7.10): bola de fogo explosiva (derrete camadas de gelo).
// NOTA (1.21.1): func_70103_a(byte) -> handleEntityEvent; "largeexplosion" vira EXPLOSION.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class EntityFireBlast extends ThrowableItemProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.FIREBALL;
   private float blastRadius;

   public EntityFireBlast(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   // compatibilidade (chamadores 1.21)
   public EntityFireBlast(Level level, LivingEntity entity, DamageProfile profile, float radius) {
      this(com.fiskmods.heroes.common.entity.SHEntities.FIRE_BLAST.get(), level);
      this.initBlast(entity, profile, radius);
   }

   public void initBlast(LivingEntity entity, DamageProfile profile, float radius) {
      this.setOwner(entity);
      this.damageProfile = profile;
      this.blastRadius = radius;
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.01F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("BlastRadius", this.blastRadius);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.blastRadius = compound.getFloat("BlastRadius");
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      if (this.tickCount > 1200) {
         this.discard();
      }

      if (this.level().isClientSide()) {
         float f = 0.1F;
         float spread = 0.2F;

         for (int i = 0; i < 2; i++) {
            SHParticleType.FLAME_BALL
               .spawn(
                  this.xo + (this.getRandom().nextFloat() - 0.5F) * f,
                  this.yo + (this.getRandom().nextFloat() - 0.5F) * f,
                  this.zo + (this.getRandom().nextFloat() - 0.5F) * f,
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread
               );
            SHParticleType.BIG_SMOKE
               .spawn(
                  this.xo + (this.getRandom().nextFloat() - 0.5F) * f,
                  this.yo + (this.getRandom().nextFloat() - 0.5F) * f,
                  this.zo + (this.getRandom().nextFloat() - 0.5F) * f,
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         Vec3 v = result.getLocation() != null ? result.getLocation() : Vectors.centerOf(this);

         if (!this.level().isClientSide()) {
            float dmg = this.damageProfile.damage();
            Entity hitEntity = result instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
            if (hitEntity != null) {
               this.damageProfile.apply(hitEntity, this.getOwner(), ModDamageSources.causeFireballDamage(this, this.getOwner()), false);
            }

            int r = Mth.floor(this.blastRadius);
            int x = Mth.floor(v.x);
            int y = Mth.floor(v.y);
            int z = Mth.floor(v.z);

            for (int x1 = -r; x1 <= r; x1++) {
               for (int y1 = -r; y1 <= r; y1++) {
                  for (int z1 = -r; z1 <= r; z1++) {
                     if (v.distanceToSqr(x + x1 + 0.5, y + y1 + 0.5, z + z1 + 0.5) < this.blastRadius * this.blastRadius) {
                        BlockPos pos = new BlockPos(x + x1, y + y1, z + z1);
                        if (this.level().getBlockState(pos).is(ModBlocks.iceLayer)) {
                           this.level().removeBlock(pos, false);
                        }
                     }
                  }
               }
            }

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.level(), v.x, v.y, v.z, this.blastRadius)) {
               if (entity != this.getOwner() && entity != hitEntity) {
                  float f = (float)FiskMath.getScaledDistance(v, Vectors.centerOf(entity), this.blastRadius);
                  this.damageProfile
                     .apply(entity, this.getOwner(), ModDamageSources.causeFireballDamage(this, this.getOwner()), Math.max(dmg * f, 1.0F) / dmg, false);
               }
            }

            if (result instanceof EntityHitResult) {
               this.level().broadcastEntityEvent(this, (byte)17);
            }

            this.discard();
         } else {
            this.setPos(v.x, v.y, v.z);
            this.handleEntityEvent((byte)17);
         }

         this.level()
            .playSound(null, this.blockPosition(), SHSounds.ENTITY_FIREBALL_EXPLODE.getEvent(), SoundSource.PLAYERS, 1.5F, 0.9F);
      }
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public void handleEntityEvent(byte b) {
      if (b == 17 && this.level().isClientSide()) {
         float spread = 1.5F;
         float spread1 = 0.5F;

         for (int i = 0; i < 60; i++) {
            SHParticleType.SHORT_FLAME
               .spawn(
                  this.getX() + (this.getRandom().nextFloat() - 0.5F) * spread,
                  this.getY() + (this.getRandom().nextFloat() - 0.5F) * spread,
                  this.getZ() + (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread1,
                  (this.getRandom().nextFloat() - 0.5F) * spread1,
                  (this.getRandom().nextFloat() - 0.5F) * spread1
               );
         }

         this.level().addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }

      super.handleEntityEvent(b);
   }
}
