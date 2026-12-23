package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.world.sfx.SmokeExplosion;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySmokeBombArrow extends EntityTrickArrow {
   public EntitySmokeBombArrow(World world) {
      super(world);
   }

   public EntitySmokeBombArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntitySmokeBombArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntitySmokeBombArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (mop.field_72307_f != null) {
         double x = mop.field_72307_f.field_72450_a;
         double y = mop.field_72307_f.field_72448_b;
         double z = mop.field_72307_f.field_72449_c;
         this.trigger(x, y, z);
      }

      super.onImpact(mop);
   }

   @Override
   public boolean onCaught(EntityLivingBase entity) {
      if (super.onCaught(entity)) {
         this.trigger(this.field_70165_t, this.field_70163_u, this.field_70161_v);
         return true;
      } else {
         return false;
      }
   }

   public void trigger(double x, double y, double z) {
      if (this.getArrowId() > 0) {
         if (!this.field_70170_p.field_72995_K) {
            SmokeExplosion.execute(this.field_70170_p, x, y, z);
            this.func_70106_y();
         }

         this.setArrowId(0);
      }
   }
}
