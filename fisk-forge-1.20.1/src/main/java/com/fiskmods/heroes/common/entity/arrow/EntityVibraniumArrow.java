package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityVibraniumArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityVibraniumArrow(Level world) {
      super(world);
   }

   public EntityVibraniumArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVibraniumArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVibraniumArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return true;
   }
}
