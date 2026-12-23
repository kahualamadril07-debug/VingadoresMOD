package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.render.entity.SHEntityRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.player.EntityPlayer;

public class PlayerPerspective {
   private static EntityRenderer renderer;
   private static EntityRenderer prevRenderer;
   public static float eyeHeight;
   public static float prevEyeHeight;
   public static float camDist;
   public static float prevCamDist;
   private static float calcCamDist = 1.0F;

   public PlayerPerspective() {
   }

   public static void tick() {
      calcCamDist = calcCamDist + (camDist - calcCamDist) / 2.0F;
   }

   private static void update(EntityPlayer player, float scale, float partialTicks) {
      prevEyeHeight = eyeHeight;
      prevCamDist = camDist;
      camDist = scale;
      eyeHeight = scale;
      float f = Vars.GLIDING_TIMER.interpolate(player);
      if (f > 0.0F || (f = Vars.FLIGHT_BOOST_TIMER.interpolate(player)) > 0.0F) {
         f = FiskMath.curve(f);
         eyeHeight *= 0.33333334F * f + (1.0F - f);
      } else if (WallCrawling.getCrawlSide(player) == 0) {
         eyeHeight *= 0.65F;
      } else {
         f = Vars.SHADOWFORM_TIMER.interpolate(player);
         eyeHeight *= 0.11111112F * f + (1.0F - f);
      }

      f = Vars.WEB_RAPPEL_TIMER.interpolate(player);
      eyeHeight *= 0.22222224F * f + (1.0F - f);
   }

   public static void renderTick(Minecraft mc, float scale, float partialTicks) {
      update(mc.field_71439_g, scale, partialTicks);
      boolean overrideCamDist = false;
      if (!shouldOverrideView() && !SHHelper.shouldOverrideReachDistance(mc.field_71439_g)) {
         if (prevRenderer != null && mc.field_71460_t == renderer) {
            mc.field_71460_t = prevRenderer;
            overrideCamDist = true;
         }
      } else {
         if (renderer == null) {
            renderer = new SHEntityRenderer(mc);
         }

         if (mc.field_71460_t != renderer) {
            prevRenderer = mc.field_71460_t;
            mc.field_71460_t = renderer;
            overrideCamDist = true;
         }
      }

      if (overrideCamDist || shouldOverrideCamDistance()) {
         SHReflection.thirdPersonDistanceField.set(mc.field_71460_t, 4.0F * calcCamDist);
      }
   }

   public static boolean shouldOverrideView() {
      return eyeHeight != 1.0F || prevEyeHeight != 1.0F;
   }

   public static boolean shouldOverrideCamDistance() {
      return calcCamDist != 1.0F || camDist != 1.0F || prevCamDist != 1.0F;
   }
}
