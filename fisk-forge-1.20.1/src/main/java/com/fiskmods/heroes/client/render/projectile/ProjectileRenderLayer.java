package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.world.level.level.Level;
import org.lwjgl.opengl.GL11;

public interface ProjectileRenderLayer {
   void setupRenderLayer();

   void cleanRenderLayer();

   default void setup(Level world, TrackingProjectile projectile) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
