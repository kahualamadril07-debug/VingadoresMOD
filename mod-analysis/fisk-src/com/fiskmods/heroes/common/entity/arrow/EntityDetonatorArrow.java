package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityDetonatorArrow extends EntityTrickArrow {
   public float grappleTimer;
   public float prevGrappleTimer;

   public EntityDetonatorArrow(World world) {
      super(world);
   }

   public EntityDetonatorArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityDetonatorArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityDetonatorArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.field_70254_i) {
         if (this.grappleTimer < 1.0F) {
            this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
         }

         if (this.inTile != null && this.field_70170_p.func_72864_z(this.xTile, this.yTile, this.zTile)) {
            this.func_70106_y();
            if (!this.field_70170_p.field_72995_K) {
               this.field_70170_p.func_72876_a(this, this.field_70165_t, this.field_70163_u, this.field_70161_v, 4.0F, true);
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
   public void func_70100_b_(EntityPlayer player) {
      if (player == this.getShooter()) {
         super.func_70100_b_(player);
      }
   }
}
