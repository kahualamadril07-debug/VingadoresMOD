package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityGrapplingPair extends AbstractEntityGrapplingHook {
   public EntityGrapplingPair(Level world) {
      super(world);
   }

   public EntityGrapplingPair(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrapplingPair(Level world, LivingEntity shooter, Entity entity) {
      super(world, shooter);
      this.hookedEntity = entity;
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
         Vec3 v = Vec3.create(this.getX() - e.getX(), this.getY() - e.getY(), this.getZ() - e.getZ())
            .normalize();
         double d = 0.9;
         double d1 = 0.35;
         v = Vectors.multiply(v, Math.min(this.getDistanceToEntity(e) / 4.0F, 1.0F) * d1);
         e.motionX = e.getDeltaMovement().x * d + v.x;
         e.motionY = e.getDeltaMovement().y * d + v.y;
         e.motionZ = e.getDeltaMovement().z * d + v.z;
         if (e.getDeltaMovement().y >= 0.0 || v.y >= 0.0) {
            e.fallDistance = 0.0F;
         }
      }
   }

   @Override
   public void onUpdateInternal() {
      if (this.hookedEntity != null) {
         if (!this.hookedEntity.isAlive()) {
            this.hookedEntity = null;
         } else if (!(this.hookedEntity instanceof Player)) {
            this.update(this.hookedEntity);
         }
      }

      if (this.inGround && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
   }
}
