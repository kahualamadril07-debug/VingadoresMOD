package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.level.Level;

public class EntityRapidWeb extends AbstractEntityWeb {
   public EntityRapidWeb(Level world) {
      super(world);
   }

   public EntityRapidWeb(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityRapidWeb(Level world, LivingEntity shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }

   @Override
   public float getStrayFactor() {
      return 0.75F;
   }
}
