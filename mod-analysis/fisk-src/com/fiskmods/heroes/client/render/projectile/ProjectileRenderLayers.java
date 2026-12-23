package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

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
         Minecraft.func_71410_x().field_71460_t.func_78463_b(0.0);
         RenderHelper.func_74519_b();
      }

      @Override
      public void cleanRenderLayer() {
         RenderHelper.func_74518_a();
         Minecraft.func_71410_x().field_71460_t.func_78483_a(0.0);
      }

      @Override
      public void setup(World world, TrackingProjectile projectile) {
         int i = projectile.getBrightnessForRender(world);
         int j = i % 65536;
         int k = i / 65536;
         OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, j, k);
         super.setup(world, projectile);
      }
   };

   ProjectileRenderLayers() {
   }
}
