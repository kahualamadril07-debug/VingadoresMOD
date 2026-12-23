package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EntityRapidWeb extends AbstractEntityWeb {
   public EntityRapidWeb(World world) {
      super(world);
   }

   public EntityRapidWeb(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityRapidWeb(World world, EntityLivingBase shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }

   @Override
   public float getStrayFactor() {
      return 0.75F;
   }
}
