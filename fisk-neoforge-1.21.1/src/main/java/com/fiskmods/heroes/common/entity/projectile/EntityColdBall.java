// Port fiel de EntityColdBall (1.7.10): bola de gelo que detona FreezeExplosion no impacto.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.world.FreezeExplosion;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class EntityColdBall extends ThrowableItemProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.COLD_BALL;
   private float radius = 1.0F;

   public EntityColdBall(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   // compatibilidade (chamadores 1.21)
   public EntityColdBall(Level level, LivingEntity entity, DamageProfile profile, float r) {
      this(com.fiskmods.heroes.common.entity.SHEntities.COLD_BALL.get(), level);
      this.initColdBall(entity, profile, r);
   }

   public void initColdBall(LivingEntity entity, DamageProfile profile, float r) {
      this.setOwner(entity);
      this.damageProfile = profile;
      this.radius = r;
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.5F, 1.0F);
   }

   public DamageProfile getDamageProfile() {
      return this.damageProfile;
   }

   public float getRadius() {
      return this.radius;
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.03F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("Radius", this.radius);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.radius = compound.getFloat("Radius");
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
         float spread = 0.15F;

         for (int i = 0; i < 5; i++) {
            SHParticleType.CRYO_SMOKE
               .spawn(
                  this.getX(),
                  this.getY(),
                  this.getZ(),
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread,
                  (this.getRandom().nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   @Override
   protected void onHit(HitResult result) {
      if (!this.level().isClientSide()) {
         if (SHHelper.shouldIgnoreCollision(this.level(), result)) {
            return;
         }

         if (result instanceof EntityHitResult entityHit && result.getLocation() != null) {
            this.setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
         }

         Entity owner = this.getOwner();
         FreezeExplosion.create(this.level(), owner, this.damageProfile, this.getX(), this.getY(), this.getZ(), this.radius, true, true);
         this.discard();
      }
   }
}
