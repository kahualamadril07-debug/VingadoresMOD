// Port fiel de EntityGrapplingHook (1.7.10) — gancho da pistola de grapple integral.
// NOTA (1.21.1): loadedEntityList (1.7) ≈ ServerLevel.getEntities().getAll().
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityGrapplingHook extends AbstractEntityGrapplingHook {
   public EntityGrapplingHook(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
      if (player == this.getShooter()) {
         if (heldItem.isEmpty()
            || heldItem.getItem() != ModItems.grapplingGun
            || SHReflection.getSwingProgressInt(player) == 1
            || iter != null && !iter.hero.hasPermission(player, "USE_GRAPPLING_GUN")
            || Vars.GLIDING.get(player)) {
            this.discard();
         }

         if (this.inGround || this.hookedEntity != null) {
            Entity e = player;
            Vec3 v = new Vec3(this.getX() - player.getX(), this.getY() - player.getY(), this.getZ() - player.getZ()).normalize();
            double d = 0.9;
            double d1 = 0.35;
            if (this.hookedEntity != null) {
               e = this.hookedEntity;
               d1 *= -0.7;
            }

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
   public void onUpdateInternal() {
      // NOTA (1.21.1): loadedEntityList (1.7) ≈ ServerLevel.getEntities().getAll()
      if (this.level() instanceof ServerLevel serverLevel) {
         for (Entity e : serverLevel.getEntities().getAll()) {
            if (e instanceof EntityGrapplingHook hook && !(e instanceof EntityGrapplingPair)) {
               if (hook != this && hook.isAlive() && hook.getShooter() == this.getShooter()) {
                  if (hook.tickCount <= this.tickCount) {
                     this.discard();
                     return;
                  }

                  hook.discard();
               }
            }
         }
      }

      if ((this.inGround || this.hookedEntity != null) && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }

      if (this.hookedEntity != null) {
         if (!this.hookedEntity.isRemoved()) {
            this.setPos(
               this.hookedEntity.getX(),
               this.hookedEntity.getBoundingBox().minY + this.hookedEntity.getBbHeight() / 2.0F,
               this.hookedEntity.getZ()
            );
            return;
         }

         this.setHookedEntity(null);
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult hit) {
      if (!this.level().isClientSide() && this.hookedEntity == null && hit.getEntity() != null && hit.getEntity() != this.getShooter()) {
         this.hookWithNotify(hit.getEntity());
      }
   }
}
