package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityGlitchArrow extends EntityTrickArrow implements INonSolid {
   public EntityGlitchArrow(Level world) {
      super(world);
   }

   public EntityGlitchArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGlitchArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityGlitchArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void init(LivingEntity shooter, boolean horizontalBow) {
      super.init(shooter, horizontalBow);
      this.noClip = true;
   }

   @Override
   protected void checkInGround() {
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
   }
}
