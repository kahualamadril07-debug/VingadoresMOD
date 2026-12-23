package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class EntityGrapplingHook extends AbstractEntityGrapplingHook {
   public EntityGrapplingHook(Level world) {
      super(world);
   }

   public EntityGrapplingHook(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrapplingHook(Level world, LivingEntity shooter) {
      super(world, shooter);
   }

   @Override
   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
      if (player == this.getShooter()) {
         if (heldItem == null
            || heldItem.getItem() != ModItems.grapplingGun
            || player.swingProgressInt == 1
            || iter != null && !iter.hero.hasPermission(player, "USE_GRAPPLING_GUN")
            || Vars.GLIDING.get(player)) {
            this.setDead();
         }

         if (this.inGround || this.hookedEntity != null) {
            Entity e = player;
            Vec3 v = Vec3.createVectorHelper(
                  this.posX - player.posX, this.posY - player.posY, this.posZ - player.posZ
               )
               .normalize();
            double d = 0.9;
            double d1 = 0.35;
            if (this.hookedEntity != null) {
               e = this.hookedEntity;
               d1 *= -0.7;
            }

            v = Vectors.multiply(v, Math.min(this.getDistanceToEntity(player) / 4.0F, 1.0F) * d1);
            e.motionX = e.motionX * d + v.xCoord;
            e.motionY = e.motionY * d + v.yCoord;
            e.motionZ = e.motionZ * d + v.zCoord;
            if (e.motionY >= 0.0 || v.yCoord >= 0.0) {
               e.fallDistance = 0.0F;
            }
         }
      }
   }

   @Override
   public void onUpdateInternal() {
      for (Entity e : this.worldObj.loadedEntityList) {
         if (e instanceof EntityGrapplingHook && !(e instanceof EntityGrapplingPair)) {
            EntityGrapplingHook hook = (EntityGrapplingHook)e;
            if (hook != this && hook.isEntityAlive() && hook.getShooter() == this.getShooter()) {
               if (hook.ticksExisted <= this.ticksExisted) {
                  this.setDead();
                  return;
               }

               hook.setDead();
            }
         }
      }

      if ((this.inGround || this.hookedEntity != null) && this.grappleTimer < 1.0F) {
         this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
      }

      if (this.hookedEntity != null) {
         if (!this.hookedEntity.isDead) {
            this.posX = this.hookedEntity.posX;
            this.posY = this.hookedEntity.boundingBox.minY + this.hookedEntity.height / 2.0F;
            this.posZ = this.hookedEntity.posZ;
            return;
         }

         this.hookedEntity = null;
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote && this.hookedEntity == null && mop.entityHit != null && mop.entityHit != this.getShooter()) {
         this.hookWithNotify(mop.entityHit);
      }
   }
}
