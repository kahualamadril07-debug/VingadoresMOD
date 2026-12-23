package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

public enum ProjectileRenderLayers implements ProjectileRenderLayer {
   DEFAULT {
      @Override
      public void setupRenderLayer() {
      }

      @Override
      public void cleanRenderLayer() {
      }
   },
   LASER {
      @Override
      public void setupRenderLayer() {
         GL11.glEnable(3042);
         GL11.glDisable(2884);
         GL11.glDisable(3008);
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glDepthMask(false);
         GL11.glBlendFunc(770, 32772);
         GL11.glAlphaFunc(516, 0.003921569F);
         GL11.glShadeModel(7425);
      }

      @Override
      public void cleanRenderLayer() {
         GL11.glDisable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glShadeModel(7424);
         GL11.glDepthMask(true);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glEnable(3008);
         GL11.glEnable(2884);
      }
   },
   SHADING {
      @Override
      public void setupRenderLayer() {
         Minecraft.getMinecraft().entityRenderer.enableLightmap(0.0);
         RenderHelper.enableStandardItemLighting();
      }

      @Override
      public void cleanRenderLayer() {
         RenderHelper.disableStandardItemLighting();
         Minecraft.getMinecraft().entityRenderer.disableLightmap(0.0);
      }

      @Override
      public void setup(Level world, TrackingProjectile projectile) {
         int i = projectile.getBrightnessForRender(world);
         int j = i % 65536;
         int k = i / 65536;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, j, k);
         super.setup(world, projectile);
      }
   };

   ProjectileRenderLayers() {
   }
}
