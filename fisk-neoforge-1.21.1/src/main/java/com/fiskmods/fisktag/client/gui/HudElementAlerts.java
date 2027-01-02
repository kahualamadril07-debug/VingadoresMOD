package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementAlerts (fisktag 1.7.10): banner de alertas da partida.
 * NOTA (1.21.1): o fundo em gradiente e as setas em polígono do Tessellator viram fills
 * (as setas como retângulos inclinados aproximados via pose).
 */
public class HudElementAlerts extends HudElement {
   private static final int ALERT_TIME = 60;
   private static final int TICKS_FADEIN = 6;
   private static final int TICKS_FADEOUT = 8;
   private final List<HudElementAlerts.Alert> alerts = new ArrayList<>();

   public HudElementAlerts(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         this.alerts.forEach(t -> t.render(type, width, height, mouseX, mouseY, partialTicks));
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         this.alerts.removeIf(HudElementAlerts.Alert::tick);
      }
   }

   public void alert(int color, String topText, String bottomText) {
      this.alerts.forEach(HudElementAlerts.Alert::exit);
      this.alerts.add(new HudElementAlerts.Alert(color, topText, bottomText));
   }

   public static void addAlert(int color, String topText, String bottomText) {
      ClientProxyFT.GUI_OVERLAY.hudAlerts.alert(color, topText, bottomText);
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   private class Alert {
      private float timer;
      private float prevTimer;
      private boolean finished;
      private int ticks;
      private final int color;
      private final String topText;
      private final String bottomText;

      public Alert(int color, String topText, String bottomText) {
         this.color = color;
         this.topText = topText;
         this.bottomText = bottomText;
      }

      private float getTimer() {
         return SHRenderHelper.interpolate(this.timer, this.prevTimer);
      }

      private boolean tick() {
         this.prevTimer = this.timer;
         this.ticks++;
         if (this.ticks > 60) {
            this.exit();
         }

         if (this.finished) {
            if (this.timer >= 0.0F && (this.timer -= 0.125F) < 0.0F) {
               return true;
            }
         } else if (this.timer < 1.0F) {
            this.timer += 0.16666667F;
         }

         return this.timer < 0.0F;
      }

      private void exit() {
         this.finished = true;
      }

      private void render(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
         int x = width / 2;
         int y = 60;
         float t = this.getTimer();
         int alpha = Math.round(255.0F * t) & 0xFF;
         String top = I18n.get(this.topText);
         String bottom = I18n.get(this.bottomText);
         float offset = Math.max(HudElementAlerts.this.stringWidth(top) * 1.5F, HudElementAlerts.this.stringWidth(bottom)) / 2.0F + 8.0F;
         float w = (85.0F + offset) * FiskMath.curve(t);
         float h = 20.0F;
         HudElementAlerts.this.setupAlpha();
         HudElementAlerts.this.graphics.fill((int)(x - w), (int)(y - h), (int)(x + w), (int)(y + h), argb(0, Math.round(0.3F * t * 255.0F / 2.0F)));
         float f1 = FiskMath.curve(Math.min(t * 1.25F, 1.0F));
         float f2 = FiskMath.curve(Math.max(t * 1.25F - 0.25F, 0.0F));
         float offset1 = offset - Mth.sin((float)(Math.PI * (this.ticks + partialTicks) / 60.0 * 4.0)) * 4.0F + 2.0F;
         offset -= Mth.sin((float)(Math.PI * (this.ticks + partialTicks) / 60.0 * 4.0 + 0.6F)) * 4.0F + 2.0F;
         int a0 = Math.round(255.0F * t);
         int a1 = Math.round(220.0F * t);
         int c0 = SHRenderHelper.getHalfShadowColor(this.color);
         int c1 = SHRenderHelper.blend(this.color, c0, 0.5F);
         this.renderArrow(x - 72 - offset + 55.0F * f1, y, 6.0F, 13.0F, 10.0F, c0, c1, a0, a1);
         this.renderArrow(x - 72 - offset1 + 39.0F * f2, y, 4.0F, 13.0F, 10.0F, c0, c1, a0, a1);
         this.renderArrow(x + 72 + offset - 55.0F * f1, y, 6.0F, 13.0F, -10.0F, c0, c1, a0, a1);
         this.renderArrow(x + 72 + offset1 - 39.0F * f2, y, 4.0F, 13.0F, -10.0F, c0, c1, a0, a1);
         if (alpha > 4) {
            HudElementAlerts.this.drawCentered(ChatFormatting.GRAY + bottom, x, y + 4, 16777215 | alpha << 24);
            HudElementAlerts.this.graphics.pose().pushPose();
            HudElementAlerts.this.graphics.pose().translate(x, y - 12, 0.0F);
            HudElementAlerts.this.graphics.pose().scale(1.5F, 1.5F, 1.0F);
            HudElementAlerts.this.drawCentered(I18n.get(this.topText), 0, 0, this.color | alpha << 24);
            HudElementAlerts.this.graphics.pose().popPose();
         }

         HudElementAlerts.this.resetColor();
         HudElementAlerts.this.finishAlpha();
      }

      private void renderArrow(float x, float y, float w, float h, float offset, int c0, int c1, int a0, int a1) {
         int a2 = (a0 + a1) / 2;
         // aprox.: chevron do original como barra inclinada (NOTA no javadoc da classe)
         HudElementAlerts.this.graphics.pose().pushPose();
         HudElementAlerts.this.graphics.pose().translate(x, y, 0.0F);
         HudElementAlerts.this.graphics.pose().mulPose(new org.joml.Quaternionf().setAngleAxis((float)Math.atan2(h, w * 2.0), new org.joml.Vector3f(0.0F, 0.0F, 1.0F)));
         HudElementAlerts.this.graphics.fill((int)-w, -2, (int)w, 2, argb(c1, a2));
         HudElementAlerts.this.graphics.pose().popPose();
         HudElementAlerts.this.graphics.fill((int)(x - w + offset), (int)(y - 2), (int)(x + w + offset), (int)(y + 2), argb(this.color, a0));
      }
   }
}
