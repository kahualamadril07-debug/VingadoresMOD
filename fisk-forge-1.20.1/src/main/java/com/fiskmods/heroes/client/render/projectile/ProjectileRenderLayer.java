package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

public interface ProjectileRenderLayer {
   void setupRenderLayer();

   void cleanRenderLayer();

   default void setup(Level world, TrackingProjectile projectile) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
