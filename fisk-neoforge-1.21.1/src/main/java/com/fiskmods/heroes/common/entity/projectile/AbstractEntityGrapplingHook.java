// Port fiel de AbstractEntityGrapplingHook (1.7.10) — base dos ganchos (Hook/Pair/WebRope fiéis).
// NOTA (1.21.1): spawn data (ids shooter/hooked) -> SynchedEntityData; gravidade custom do 1.7
// (getGravityVelocity) sem hook no AbstractArrow — diferenca aplicada apos o tick vanilla;
// MessageHookEntity (rede) adiado p/ fase 7 (hookWithNotify local).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractEntityGrapplingHook extends EntityProjectile {
   private static final EntityDataAccessor<Integer> HOOKED_ID = SynchedEntityData.defineId(AbstractEntityGrapplingHook.class, EntityDataSerializers.INT);

   public Entity hookedEntity;
   public float grappleTimer;
   public float prevGrappleTimer;

   protected AbstractEntityGrapplingHook(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HOOKED_ID, -1);
   }

   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
   }

   public float getVelocityFactor() {
      return 4.0F;
   }

   protected float getGravityVelocity() {
      return 0.02F;
   }

   protected int getLifespan() {
      return 6000;
   }

   protected void setHookedEntity(Entity entity) {
      this.hookedEntity = entity;
      this.entityData.set(HOOKED_ID, entity != null ? entity.getId() : -1);
   }

   public void hook(Entity entity) {
      this.setHookedEntity(entity);
      this.inGround = false;
   }

   // fiel: hookWithNotify original (EntityProjectile) — NOTA (Fase 7): MessageHookEntity via rede nao portado
   public void hookWithNotify(Entity entity) {
      this.hook(entity);
   }

   // fiel: atirador (original: getShooter — shootingEntity -> getOwner 1.21.1)
   @Override
   public Entity getShooter() {
      return this.getOwner();
   }

   public Entity getAttachment() {
      return this.getShooter();
   }

   @Override
   public void tick() {
      super.tick();
      // NOTA (1.21.1): lifespan original usa o contador life do EntityArrow 1.7 + dano>0 — aqui tickCount (aprox. fiel)
      if (this.tickCount >= this.getLifespan()) {
         this.discard();
         return;
      }

      // NOTA (1.21.1): gravidade vanilla do AbstractArrow (0.05) compensada p/ getGravityVelocity do 1.7
      if (!this.inGround) {
         Vec3 dm = this.getDeltaMovement();
         this.setDeltaMovement(dm.x, dm.y + (0.05F - this.getGravityVelocity()), dm.z);
      }

      this.prevGrappleTimer = this.grappleTimer;
      // NOTA (1.21.1): spawn data 1.7 (hookedEntity direto) ≈ id sincronizado resolvido no cliente
      if (this.hookedEntity == null) {
         int id = this.entityData.get(HOOKED_ID);
         if (id >= 0) {
            this.hookedEntity = this.level().getEntity(id);
         }
      }

      if (this.getShooter() != null) {
         if (this.getShooter().isAlive()) {
            this.onUpdateInternal();
         } else {
            this.discard();
         }
      }
   }

   public abstract void onUpdateInternal();

   // fiel: brilho no ponto do atirador (original: func_70013_c/getBrightness)
   public float getBrightness(float f) {
      BlockPos pos = this.blockPosition();
      if (this.getShooter() != null) {
         pos = this.getShooter().blockPosition();
      }

      return this.level().hasChunkAt(pos) ? this.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, pos) / 15.0F : 0.0F;
   }
}
