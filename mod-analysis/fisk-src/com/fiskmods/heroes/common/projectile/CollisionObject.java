package com.fiskmods.heroes.common.projectile;

import net.minecraft.util.AxisAlignedBB;

public interface CollisionObject {
   AxisAlignedBB getBounds();

   default boolean canPierce(Projectile projectile) {
      return true;
   }
}
