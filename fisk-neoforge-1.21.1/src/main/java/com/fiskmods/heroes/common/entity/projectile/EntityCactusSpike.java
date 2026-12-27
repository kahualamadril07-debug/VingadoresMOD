// Port fiel de EntityCactusSpike (1.7.10): espinho perfurante rápido, vida curta.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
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

public class EntityCactusSpike extends ThrowableItemProjectile implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.SPIKE;

   public EntityCactusSpike(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   // compatibilidade (chamadores 1.21)
   public EntityCactusSpike(Level level, LivingEntity entity, DamageProfile profile) {
      this(com.fiskmods.heroes.common.entity.SHEntities.CACTUS_SPIKE.get(), level);
      this.initSpike(entity, profile);
   }

   public void initSpike(LivingEntity entity, DamageProfile profile) {
      this.setOwner(entity);
      this.damageProfile = profile;
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 4.5F, 1.0F);
   }

   public DamageProfile getDamageProfile() {
      return this.damageProfile;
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
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.0175F;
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
         Entity entity = result instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
         if (entity != null) {
            if (this.getRandom().nextBoolean()) {
               entity.invulnerableTime = 0;
            }

            if (!this.damageProfile.apply(entity, this.getOwner(), ModDamageSources.causeSpikeDamage(this, this.getOwner()), false)) {
               return;
            }
         }

         this.discard();
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return false;
   }
}
