package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Port fiel de FlightMouseManager (1.7.10): roll de voo controlado pelo mouse. */
public class FlightMouseManager {
   public static float roll;
   public static float prevRoll;
   public static float flapPitch;
   public static float rollTarget;

   public FlightMouseManager() {
   }

   public static boolean shouldOverride() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || !(Vars.FLIGHT_BOOST_TIMER.get(mc.player) > 0.0F)) {
         return false;
      }

      // NOTA (lote mouse/câmera): dx/dy originais liam os acumuladores do mouse handler
      // (field_74377_a/field_74375_b), inacessíveis no 1.21.1 — o giro do jogador entra
      // com o accessor de mouse da fase de câmera; estrutura e rollTarget fiéis.
      int invert = mc.options.invertYMouse().get() ? -1 : 1;
      float f1 = mc.options.sensitivity().get().floatValue() * 0.6F + 0.2F;
      float f2 = f1 * f1 * f1 * 8.0F;
      float dx = 0.0F;
      float dy = 0.0F * f2 * invert;
      float dpitch = (float) (Math.cos(roll / 180.0F * (float) Math.PI) * dy);
      rollTarget = Mth.clamp(rollTarget + dx / 8.0F, -180.0F, 180.0F);
      mc.player.turn(dx, dpitch);

      while (roll > 180.0F) {
         roll -= 360.0F;
      }

      while (roll <= -180.0F) {
         roll += 360.0F;
      }

      return true;
   }

   public static void rotateCamera(GLProxy gl, float partialTicks) {
      Minecraft mc = Minecraft.getInstance();
      float f = Vars.FLIGHT_BOOST_TIMER.interpolate(mc.player, partialTicks);
      if (f > 0.0F) {
         f = FiskMath.curve(f);
         Vec3 look = mc.player.getViewVector(partialTicks);
         // fiel: getMotion (movimento interpolado) — lote SHClientUtils; aqui o movimento atual
         Vec3 motion = mc.player.getDeltaMovement();
         double vel = motion.x * motion.x + motion.z * motion.z;
         double dir = look.x * look.x + look.z * look.z;
         if (vel > 0.0 && dir > 0.0) {
            double d = (motion.x * look.x + motion.z * look.z) / Math.sqrt(vel * dir);
            double d1 = motion.x * look.z - motion.z * look.x;
            rollTarget = (float) (Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI * Math.min(vel, 1.0) / 2.5);
         } else {
            rollTarget *= 0.8F;
         }
      }

      if (Float.isNaN(rollTarget)) {
         rollTarget = 0.0F;
      }

      rollTarget = f * Mth.clamp(rollTarget, -90.0F, 90.0F);
      roll = (rollTarget + roll * 2.0F) / 3.0F;
      if (roll != 0.0F && SHClientConfig.screenTilt.test()) {
         gl.rotate(SHRenderHelper.interpolate(roll, prevRoll), 0.0, 0.0, 1.0);
      }
   }

   public static void update() {
      prevRoll = roll;
      flapPitch = (float) (flapPitch * 0.2);
      rollTarget = (float) (rollTarget * 0.4);
   }
}
