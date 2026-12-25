package com.fiskmods.heroes.common.projectile;

import net.minecraft.world.phys.AABB;

public interface CollisionObject {
   AABB getBounds();

   default boolean canPierce(Projectile projectile) {
      return true;
   }
}
