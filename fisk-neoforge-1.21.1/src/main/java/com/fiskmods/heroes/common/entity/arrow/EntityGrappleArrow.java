// Port fiel de EntityGrappleArrow (1.7.10) — flecha gancho integral.
// NOTA (1.21.1): init() do TrickArrow 1.7 (ignoreFrustumCheck/renderDistanceWeight) sem equivalente;
// S2BPacketChangeGameState(6) adiado (rede fase 7); handlePostDamageEffects parcial (NOTA no metodo).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityGrappleArrow extends EntityTrickArrow {
   private static final EntityDataAccessor<Byte> CABLE_CUT = SynchedEntityData.defineId(EntityGrappleArrow.class, EntityDataSerializers.BYTE);

   public float fireSpread;

   public EntityGrappleArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CABLE_CUT, (byte)0);
   }

   public boolean getIsCableCut() {
      return this.entityData.get(CABLE_CUT) > 0;
   }

   public void setIsCableCut(boolean flag) {
      this.entityData.set(CABLE_CUT, (byte)(flag ? 1 : 0));
   }

   public void update(Player player, Hero hero, ItemStack heldItem) {
      if (!this.getIsCableCut()) {
         if (heldItem.isEmpty() || heldItem.getItem() != ModItems.compoundBow || SHReflection.getSwingProgressInt(player) > 0) {
            this.setIsCableCut(true);
            player.level().playSound(null, player.blockPosition(), SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.getEvent(), SoundSource.PLAYERS, 1.0F, 0.8F);
         }

         if (this.inGround && (!(this instanceof EntityVineArrow) || !((EntityVineArrow)this).getIsSnake())) {
            Entity e = player;
            Vec3 v = new Vec3(this.getX() - player.getX(), this.getY() - player.getY(), this.getZ() - player.getZ()).normalize();
            double d = 0.9;
            double d1 = 0.35;
            v = Vectors.multiply(v, Math.min(this.distanceTo(player) / 4.0F, 1.0F) * d1);
            Vec3 dm = e.getDeltaMovement();
            double ny = dm.y * d + v.y;
            e.setDeltaMovement(dm.x * d + v.x, ny, dm.z * d + v.z);
            if (ny >= 0.0 || v.y >= 0.0) {
               e.fallDistance = 0.0F;
            }
         }
      }
   }

   @Override
   public void playerTouch(Player player) {
      if (this.getIsCableCut()) {
         super.playerTouch(player);
      }
   }

   @Override
   protected boolean isBurningInternal() {
      return this.fireSpread > 0.0F && !this.getIsCableCut() || this.isOnFire();
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EnderMan);
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      if (!this.level().isClientSide()) {
         @SuppressWarnings("unchecked")
         ArrowType<EntityTrickArrow> type = (ArrowType<EntityTrickArrow>)(Object)ArrowType.getArrowById(this.getArrowId());
         if (type != null) {
            DataManager.addArrowToEntity(entityHit, type, this);
         }
      }

      // NOTA (1.21.1): knockbackStrength + applyThorn/ArthropodEnchantments do TrickArrow 1.7 —
      // sem campo/hook equivalente no port (efeitos de encantamento via hurt moderno)
   }

   @Override
   protected void onHitEntity(EntityHitResult hit) {
      Entity target = hit.getEntity();
      if (target != null && target != this.getShooter()) {
         if (this.isBurningInternal() && this.canTargetEntity(target)) {
            SHHelper.ignite(target, 100);
         }

         if (target instanceof LivingEntity living && !(target instanceof EnderMan)) {
            this.handlePostDamageEffects(living);
            // NOTA (Fase 7): S2BPacketChangeGameState(6, 0) original — rede nao portada
         }

         this.level().playSound(null, this.blockPosition(), SoundEvents.ARROW_HIT_PLAYER, SoundSource.NEUTRAL, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
         if (this.canTargetEntity(target)) {
            this.discard();
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.getIsCableCut() && (this.getShooter() == null || !this.getShooter().isAlive())) {
         this.setIsCableCut(true);
      }

      if (this.isBurningInternal()) {
         if (this.fireSpread < 1.0F) {
            this.fireSpread += 0.025F;
            this.fireSpread = Mth.clamp(this.fireSpread, 0.0F, 1.0F);
         } else if (!this.getIsCableCut()) {
            this.setIsCableCut(true);
         }
      }
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      super.inEntityUpdate(living);
      if (this.getShooter() instanceof Player player) {
         if (!this.getIsCableCut()) {
            if (player.getMainHandItem().isEmpty()
               || player.getMainHandItem().getItem() != ModItems.compoundBow
               || SHReflection.getSwingProgressInt(player) > 0) {
               this.setIsCableCut(true);
               player.level().playSound(null, player.blockPosition(), SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.getEvent(), SoundSource.PLAYERS, 1.0F, 0.8F);
            }

            if (this.xo == this.getX() && this.yo == this.getY() && this.zo == this.getZ()) {
               player.fallDistance = 0.0F;
               player.setDeltaMovement(player.getDeltaMovement().add((this.getX() - player.getX()) / 60.0, (this.getY() - player.getY()) / 60.0, (this.getZ() - player.getZ()) / 60.0));
               if (player.distanceTo(living) > 10.0F) {
                  living.fallDistance = 0.0F;
                  living.setDeltaMovement(living.getDeltaMovement().add((player.getX() - this.getX()) / 100.0, (player.getY() - this.getY()) / 100.0, (player.getZ() - this.getZ()) / 100.0));
               }
            }

            this.level().addFreshEntity(this.makeCable(living, player));
         }
      }
   }

   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return new EntityGrappleRope(this.level(), living, player);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("IsCableCut", this.getIsCableCut());
      compound.putFloat("FireSpread", this.fireSpread);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.setIsCableCut(compound.getBoolean("IsCableCut"));
      this.fireSpread = compound.getFloat("FireSpread");
   }
}
