package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerHud;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementPowerDial extends HudElement {
   public HudElementPowerDial(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         HeroIteration iter = HeroTracker.iter(this.mc.field_71439_g);
         if (iter != null) {
            HeroPackLoader.loaded().ifPresent(() -> this.renderUnsafe(iter, width, height, mouseX, mouseY, partialTicks));
         }
      }

      return true;
   }

   private void renderUnsafe(HeroIteration iter, int width, int height, int mouseX, int mouseY, float partialTicks) {
      int x = width / 2;
      int y = height / 2;
      iter.hero.getPowers().stream().flatMap(Power::getHudElements).forEach(hud -> {
         if (hud.getType() == PowerHud.Type.DIAL) {
            float max = 120.0F;
            float alpha = SHRenderHelper.interpolate(hud.fade, hud.prevFade);
            float data = SHRenderHelper.interpolate(hud.variable, hud.prevVariable);
            float angle = Math.abs(max * data);
            float totalAngle = Math.min(max * data, 0.0F) - 90.0F;
            float[] r = new float[]{15.0F, 30.0F};
            this.setupAlpha();
            GL11.glDisable(3553);
            SHRenderHelper.setGlColor(hud.getColor(this.mc.field_71439_g, iter, SHRenderHelper.RED), alpha * 0.7F);
            hud.target = hud.getData(this.mc.field_71439_g);

            for (int i = 0; i < 2; i++) {
               GL11.glBegin(7);

               for (float f1 = angle; f1 > 0.0F; f1--) {
                  float a = totalAngle + f1;
                  if (!(a > max - 90.0F) || !(a < 270.0F - max)) {
                     float rad0 = (float)Math.toRadians(a - 1.0F);
                     float rad1 = (float)Math.toRadians(a);
                     GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[0], y + MathHelper.func_76126_a(rad1) * r[0]);
                     GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[1], y + MathHelper.func_76126_a(rad1) * r[1]);
                     GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[1], y + MathHelper.func_76126_a(rad0) * r[1]);
                     GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[0], y + MathHelper.func_76126_a(rad0) * r[0]);
                  }
               }

               totalAngle += angle;
               angle = 360.0F - angle;
               GL11.glColor4f(0.0F, 0.0F, 0.0F, alpha * 0.1F);
               GL11.glEnd();
            }

            float r2 = r[1] + 1.0F;
            float a = -90.0F + max * data;
            float rad0 = (float)Math.toRadians(a - 2.0F);
            float rad1 = (float)Math.toRadians(a + 2.0F);
            GL11.glBegin(7);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, alpha * 0.5F);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r[0], y + MathHelper.func_76126_a(rad1) * r[0]);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad1) * r2, y + MathHelper.func_76126_a(rad1) * r2);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r2, y + MathHelper.func_76126_a(rad0) * r2);
            GL11.glVertex2f(x + MathHelper.func_76134_b(rad0) * r[0], y + MathHelper.func_76126_a(rad0) * r[0]);
            GL11.glEnd();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            this.finishAlpha();
         }
      });
   }
}
