// Port fiel de EntityGrapplingPair (1.7.10) — par de ganchos integral.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityGrapplingPair extends AbstractEntityGrapplingHook {
   public EntityGrapplingPair(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   public EntityGrapplingPair(EntityType<? extends AbstractArrow> type, Level level, LivingEntity shooter, Entity entity) {
      super(type, level);
      this.setOwner(shooter);
      this.setPos(shooter.getX(), shooter.getEyeY(), shooter.getZ());
      this.setHookedEntity(entity);
   }

   @Override
   protected int getLifespan() {
      return 100;
   }

   @Override
   public Entity getAttachment() {
      return this.hookedEntity;
   }

   @Override
   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
      this.update(player);
   }

   public void update(Entity e) {
      if (this.hookedEntity == e && this.inGround) {
         Vec3 v = new Vec3(this.getX() - e.getX(), this.getY() - e.getY(), this.getZ() - e.getZ()).normalize();
         double d = 0.9;
         double d1 = 0.35;
         v = Vectors.multiply(v, Math.min(this.distanceTo(e) / 4.0F, 1.0F) * d1);
         Vec3 dm = e.getDeltaMovement();
         double ny = dm.y * d + v.y;
         e.setDeltaMovement(dm.x * d + v.x, ny, dm.z * d + v.z);
         if (ny >= 0.0 || v.y >= 0.0) {
            e.fallDistance = 0.0F;
         }
      }
   }

   @Override
   public void onUpdateInternal() {
      if (this.hookedEntity != null) {
         if (!this.hookedEntity.isAlive()) {
            this.setHookedEntity(null);
         } else if (!(this.hookedEntity instanceof Player)) {
            this.update(this.hookedEntity);
         }
      }

      if (this.inGround && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult hit) {
   }
}
