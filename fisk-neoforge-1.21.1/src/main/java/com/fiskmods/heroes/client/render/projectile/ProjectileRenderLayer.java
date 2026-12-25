package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.level.Level;

/** Port fiel de ProjectileRenderLayer (1.7.10): estado GL por camada de projéteis. */
public interface ProjectileRenderLayer {
   void setupRenderLayer();

   void cleanRenderLayer();

   default void setup(Level world, TrackingProjectile projectile) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F); // fiel: glColor4f(1,1,1,1)
   }
}
