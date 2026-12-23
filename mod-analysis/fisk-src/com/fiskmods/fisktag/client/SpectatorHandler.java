package com.fiskmods.fisktag.client;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class SpectatorHandler {
   private static Vec3 motion = Vec3.func_72443_a(0.0, 0.0, 0.0);
   private static Vec3 offset = Vec3.func_72443_a(0.0, 0.0, 0.0);
   private static Vec3 prevOffset = Vec3.func_72443_a(0.0, 0.0, 0.0);

   public SpectatorHandler() {
   }

   public static void reset() {
      motion = Vec3.func_72443_a(0.0, 0.0, 0.0);
      offset = Vec3.func_72443_a(0.0, 0.0, 0.0);
      prevOffset = Vec3.func_72443_a(0.0, 0.0, 0.0);
   }

   public static boolean isSpectating(EntityPlayer player) {
      return FTHelper.isGameInProgress(player.field_70170_p) && FTPlayerData.PlayerState.get(player) == FTPlayerData.PlayerState.SPECTATING;
   }

   public static void applyTransformation(Entity entity, boolean negate) {
      Vec3 v = Vectors.interpolate(offset, prevOffset, ClientRenderHandler.renderTick);
      if (negate) {
         v = Vec3.func_72443_a(-v.field_72450_a, -v.field_72448_b, -v.field_72449_c);
      }

      entity.field_70165_t = entity.field_70165_t + v.field_72450_a;
      entity.field_70163_u = entity.field_70163_u + v.field_72448_b;
      entity.field_70161_v = entity.field_70161_v + v.field_72449_c;
      entity.field_70169_q = entity.field_70169_q + v.field_72450_a;
      entity.field_70167_r = entity.field_70167_r + v.field_72448_b;
      entity.field_70166_s = entity.field_70166_s + v.field_72449_c;
      entity.field_70142_S = entity.field_70142_S + v.field_72450_a;
      entity.field_70137_T = entity.field_70137_T + v.field_72448_b;
      entity.field_70136_U = entity.field_70136_U + v.field_72449_c;
   }

   public static void update(Minecraft mc) {
      prevOffset = Vectors.copy(offset);
      Vec3 impulse = Vec3.func_72443_a(0.0, 0.0, 0.0);
      float speed = mc.field_71474_y.field_151444_V.func_151470_d() ? 0.8F : 0.4F;
      if (mc.field_71474_y.field_74370_x.func_151470_d()) {
         impulse.field_72450_a++;
      }

      if (mc.field_71474_y.field_74366_z.func_151470_d()) {
         impulse.field_72450_a--;
      }

      if (mc.field_71474_y.field_74351_w.func_151470_d()) {
         impulse.field_72449_c++;
      }

      if (mc.field_71474_y.field_74368_y.func_151470_d()) {
         impulse.field_72449_c--;
      }

      impulse.func_72440_a(-SHRenderHelper.interpolate(mc.field_71439_g.field_70125_A, mc.field_71439_g.field_70127_C) * (float) Math.PI / 180.0F);
      impulse.func_72442_b(-SHRenderHelper.interpolate(mc.field_71439_g.field_70177_z, mc.field_71439_g.field_70126_B) * (float) Math.PI / 180.0F);
      if (mc.field_71474_y.field_74314_A.func_151470_d()) {
         impulse.field_72448_b++;
      }

      if (mc.field_71474_y.field_74311_E.func_151470_d()) {
         impulse.field_72448_b--;
      }

      motion = Vectors.add(Vectors.multiply(motion, 0.7), Vectors.multiply(impulse.func_72432_b(), speed));
      offset = Vectors.add(offset, motion);
   }
}
