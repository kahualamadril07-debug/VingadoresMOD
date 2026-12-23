package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityImpactWeb extends AbstractEntityWeb {
   public EntityImpactWeb(Level world) {
      super(world);
   }

   public EntityImpactWeb(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityImpactWeb(Level world, LivingEntity shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }
}
