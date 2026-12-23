package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class FlightMouseManager {
   private static Minecraft mc = Minecraft.func_71410_x();
   public static float roll;
   public static float prevRoll;
   public static float flapPitch;
   public static float rollTarget;

   public FlightMouseManager() {
   }

   public static boolean shouldOverride() {
      if (!(Vars.FLIGHT_BOOST_TIMER.get(mc.field_71439_g) > 0.0F)) {
         return false;
      }

      mc.field_71417_B.func_74374_c();
      int invert = mc.field_71474_y.field_74338_d ? -1 : 1;
      float f1 = mc.field_71474_y.field_74341_c * 0.6F + 0.2F;
      float f2 = f1 * f1 * f1 * 8.0F;
      float dx = mc.field_71417_B.field_74377_a * f2;
      float dy = mc.field_71417_B.field_74375_b * f2 * invert;
      float dpitch = (float)(Math.cos((float)(roll / 180.0F * Math.PI)) * dy);
      rollTarget = MathHelper.func_76131_a(rollTarget + dx / 8.0F, -180.0F, 180.0F);
      mc.field_71439_g.func_70082_c(dx, dpitch);

      while (roll > 180.0F) {
         roll -= 360.0F;
      }

      while (roll <= -180.0F) {
         roll += 360.0F;
      }

      return true;
   }

   public static void rotateCamera(GLProxy gl, float partialTicks) {
      float f = Vars.FLIGHT_BOOST_TIMER.interpolate(mc.field_71439_g, partialTicks);
      if (f > 0.0F) {
         f = FiskMath.curve(f);
         Vec3 look = mc.field_71439_g.func_70676_i(partialTicks);
         Vec3 motion = SHClientUtils.getMotion(mc.field_71439_g);
         double vel = motion.field_72450_a * motion.field_72450_a + motion.field_72449_c * motion.field_72449_c;
         double dir = look.field_72450_a * look.field_72450_a + look.field_72449_c * look.field_72449_c;
         if (vel > 0.0 && dir > 0.0) {
            double d = (motion.field_72450_a * look.field_72450_a + motion.field_72449_c * look.field_72449_c) / Math.sqrt(vel * dir);
            double d1 = motion.field_72450_a * look.field_72449_c - motion.field_72449_c * look.field_72450_a;
            rollTarget = (float)(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI * Math.min(vel, 1.0) / 2.5);
         } else {
            rollTarget *= 0.8F;
         }
      }

      if (Float.isNaN(rollTarget)) {
         rollTarget = 0.0F;
      }

      rollTarget = f * MathHelper.func_76131_a(rollTarget, -90.0F, 90.0F);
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
