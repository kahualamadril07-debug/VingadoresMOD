package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EntityImpactWeb extends AbstractEntityWeb {
   public EntityImpactWeb(World world) {
      super(world);
   }

   public EntityImpactWeb(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityImpactWeb(World world, EntityLivingBase shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }
}
