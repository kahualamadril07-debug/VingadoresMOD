package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropCameraShake;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHClientUtils;
import net.minecraft.client.Minecraft;

public class CameraHandler {
   public CameraHandler() {
   }

   public static void orient(GLProxy gl, float partialTicks) {
      Minecraft mc = Minecraft.func_71410_x();
      HeroIteration iter = HeroTracker.iter(mc.field_71439_g);
      FlightMouseManager.rotateCamera(gl, partialTicks);
      GunEffectManager.rotateCamera(gl, partialTicks);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, mc.field_71439_g);

         for (RenderPropCameraShake shake : renderer.getProps(RenderPropCameraShake.class, mc.field_71439_g)) {
            if (shake.factor > 0.0F) {
               double vel = SHClientUtils.getMotion(mc.field_71439_g).func_72433_c();
               float f = (float)(shake.factor * Math.pow(vel, shake.intensity));
               RandFunc.INSTANCE.set(mc.field_71439_g.field_70173_aa);
               gl.rotate((1.0F - RandFunc.INSTANCE.next() * 2.0F) * f, 0.0, 0.0, 1.0);
               gl.rotate((1.0F - RandFunc.INSTANCE.next() * 2.0F) * f, 0.0, 1.0, 0.0);
               gl.rotate((1.0F - RandFunc.INSTANCE.next() * 2.0F) * f, 1.0, 0.0, 0.0);
            }
         }
      }

      float f = WallCrawling.getInvertTimer(mc.field_71439_g);
      float f1 = Vars.WEB_RAPPEL_TIMER.interpolate(mc.field_71439_g, partialTicks);
      if (f != 0.0F) {
         gl.rotate(f * 180.0F, 0.0, 0.0, 1.0);
      }

      if (f1 != 0.0F) {
         gl.rotate(f1 * 180.0F, 0.0, 0.0, 1.0);
      }
   }
}
