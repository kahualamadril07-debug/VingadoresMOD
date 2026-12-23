package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class FlightMouseManager {
   private static Minecraft mc = Minecraft.getMinecraft();
   public static float roll;
   public static float prevRoll;
   public static float flapPitch;
   public static float rollTarget;

   public FlightMouseManager() {
   }

   public static boolean shouldOverride() {
      if (!(Vars.FLIGHT_BOOST_TIMER.get(mc.thePlayer) > 0.0F)) {
         return false;
      }

      mc.mouseHelper.mouseXYChange();
      int invert = mc.gameSettings.invertMouse ? -1 : 1;
      float f1 = mc.gameSettings.mouseSensitivity * 0.6F + 0.2F;
      float f2 = f1 * f1 * f1 * 8.0F;
      float dx = mc.mouseHelper.deltaX * f2;
      float dy = mc.mouseHelper.deltaY * f2 * invert;
      float dpitch = (float)(Math.cos((float)(roll / 180.0F * Math.PI)) * dy);
      rollTarget = Mth.clamp_float(rollTarget + dx / 8.0F, -180.0F, 180.0F);
      mc.thePlayer.setAngles(dx, dpitch);

      while (roll > 180.0F) {
         roll -= 360.0F;
      }

      while (roll <= -180.0F) {
         roll += 360.0F;
      }

      return true;
   }

   public static void rotateCamera(GLProxy gl, float partialTicks) {
      float f = Vars.FLIGHT_BOOST_TIMER.interpolate(mc.thePlayer, partialTicks);
      if (f > 0.0F) {
         f = FiskMath.curve(f);
         Vec3 look = mc.thePlayer.getLook(partialTicks);
         Vec3 motion = SHClientUtils.getMotion(mc.thePlayer);
         double vel = motion.xCoord * motion.xCoord + motion.zCoord * motion.zCoord;
         double dir = look.xCoord * look.xCoord + look.zCoord * look.zCoord;
         if (vel > 0.0 && dir > 0.0) {
            double d = (motion.xCoord * look.xCoord + motion.zCoord * look.zCoord) / Math.sqrt(vel * dir);
            double d1 = motion.xCoord * look.zCoord - motion.zCoord * look.xCoord;
            rollTarget = (float)(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI * Math.min(vel, 1.0) / 2.5);
         } else {
            rollTarget *= 0.8F;
         }
      }

      if (Float.isNaN(rollTarget)) {
         rollTarget = 0.0F;
      }

      rollTarget = f * Mth.clamp_float(rollTarget, -90.0F, 90.0F);
      roll = (rollTarget + roll * 2.0F) / 3.0F;
      if (roll != 0.0F && SHClientConfig.screenTilt.test()) {
         gl.rotate(SHRenderHelper.interpolate(roll, prevRoll), 0.0, 0.0, 1.0);
      }
   }

   public static void update() {
      prevRoll = roll;
      flapPitch = (float)(flapPitch * 0.2);
      rollTarget = (float)(rollTarget * 0.4);
   }
}
