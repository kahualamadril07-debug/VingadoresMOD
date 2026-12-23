package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerHud;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementPowerCircle extends HudElement {
   public HudElementPowerCircle(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
         if (iter != null) {
            HeroPackLoader.loaded().ifPresent(() -> this.renderUnsafe(iter, width, height, mouseX, mouseY, partialTicks));
         }
      }

      return true;
   }

   private void renderUnsafe(HeroIteration iter, int width, int height, int mouseX, int mouseY, float partialTicks) {
      int x = width / 2;
      int y = height / 2;
      iter.hero
         .getPowers()
         .stream()
         .flatMap(Power::getHudElements)
         .forEach(
            hud -> {
               float data;
               float alpha;
               if (hud.getType() == PowerHud.Type.CIRCLE
                  && hud.shouldRender(this.mc.thePlayer)
                  && (data = hud.getData(this.mc.thePlayer)) > 0.0F
                  && (alpha = FiskMath.animate(data, 1.0F, 0.0F, 0.2F, 0.1F)) > 0.0F) {
                  float angle = 360.0F * data;
                  float totalAngle = 90.0F;
                  float[] r = new float[]{15.0F, 30.0F};
                  this.setupAlpha();
                  GL11.glDisable(3553);
                  SHRenderHelper.setGlColor(hud.getColor(this.mc.thePlayer, iter, SHRenderHelper.RED), alpha * 0.7F);

                  for (int i = 0; i < 2; i++) {
                     GL11.glBegin(7);

                     for (float f = angle; f > 0.0F; f--) {
                        float rad0 = (float)Math.toRadians(totalAngle + f - 1.0F);
                        float rad1 = (float)Math.toRadians(totalAngle + f);
                        GL11.glVertex2f(x + Mth.cos(rad1) * r[0], y + Mth.sin(rad1) * r[0]);
                        GL11.glVertex2f(x + Mth.cos(rad1) * r[1], y + Mth.sin(rad1) * r[1]);
                        GL11.glVertex2f(x + Mth.cos(rad0) * r[1], y + Mth.sin(rad0) * r[1]);
                        GL11.glVertex2f(x + Mth.cos(rad0) * r[0], y + Mth.sin(rad0) * r[0]);
                     }

                     totalAngle += angle;
                     angle = 360.0F - angle;
                     GL11.glColor4f(0.0F, 0.0F, 0.0F, alpha * 0.1F);
                     GL11.glEnd();
                  }

                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  GL11.glEnable(3553);
                  this.finishAlpha();
               }
            }
         );
   }
}
