package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityDetonatorArrow extends EntityTrickArrow {
   public float grappleTimer;
   public float prevGrappleTimer;

   public EntityDetonatorArrow(Level world) {
      super(world);
   }

   public EntityDetonatorArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityDetonatorArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityDetonatorArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.inGround) {
         if (this.grappleTimer < 1.0F) {
            this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
         }

         if (this.inTile != null && this.worldObj.isBlockIndirectlyGettingPowered(this.xTile, this.yTile, this.zTile)) {
            this.setDead();
            if (!this.worldObj.isRemote) {
               this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 4.0F, true);
            }
         }
      }
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
   }

   @Override
   public void onCollideWithPlayer(Player player) {
      if (player == this.getShooter()) {
         super.onCollideWithPlayer(player);
      }
   }
}
