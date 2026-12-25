package com.fiskmods.heroes.common.projectile;

import net.minecraft.world.phys.AABB;

/** Port fiel de CollisionObject (1.7.10): objeto colidível por projéteis simulados. */
public interface CollisionObject {
   AABB getBounds();

   default boolean canPierce(Projectile projectile) {
      return true;
   }
}
