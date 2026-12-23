package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityExcessiveArrow extends EntityTrickArrow {
   public EntityExcessiveArrow(Level world) {
      super(world);
   }

   public EntityExcessiveArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityExcessiveArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityExcessiveArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      return false;
   }
}
