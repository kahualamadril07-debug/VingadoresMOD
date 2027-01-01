package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Port fiel de PlayerPerspective (1.7.10) — escala de eyeHeight e distancia de camera por poderes
 * (gliding/flight boost/wall crawling/shadowform/web rappel).
 *
 * <p>NOTA (1.21.1): o renderTick original trocava o EntityRenderer do cliente por SHEntityRenderer
 * (ASM) e ajustava o campo thirdPersonDistance por reflexao — sem equivalente no 1.21.1
 * (GameRenderer nao e substituivel; SHReflection.thirdPersonDistanceField e null no port).
 * Ficam fieis o estado (eyeHeight/camDist), o tick() de suavizacao (chamado pelo
 * ClientRenderHandler, como no original) e o update(); a troca de renderer/ajuste de campo
 * fica adiada ao lote render/ASM, junto do chamador ASM do renderTick.</p>
 */
public class PlayerPerspective {
   public static float eyeHeight;
   public static float prevEyeHeight;
   public static float camDist;
   public static float prevCamDist;
   private static float calcCamDist = 1.0F;

   public PlayerPerspective() {
   }

   // fiel: tick original — suaviza calcCamDist em direcao a camDist
   public static void tick() {
      calcCamDist = calcCamDist + (camDist - calcCamDist) / 2.0F;
   }

   // fiel: update original — eyeHeight a partir da escala e dos timers de poder interpolados
   private static void update(Player player, float scale, float partialTicks) {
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

   // fiel: renderTick original — so o update() e portavel; a troca do EntityRenderer
   // (SHEntityRenderer via ASM) e o ajuste de thirdPersonDistance nao tem equivalente 1.21.1
   public static void renderTick(Minecraft mc, float scale, float partialTicks) {
      update(mc.player, scale, partialTicks);
   }

   // fiel: shouldOverrideView original
   public static boolean shouldOverrideView() {
      return eyeHeight != 1.0F || prevEyeHeight != 1.0F;
   }

   // fiel: shouldOverrideCamDistance original
   public static boolean shouldOverrideCamDistance() {
      return calcCamDist != 1.0F || camDist != 1.0F || prevCamDist != 1.0F;
   }
}
