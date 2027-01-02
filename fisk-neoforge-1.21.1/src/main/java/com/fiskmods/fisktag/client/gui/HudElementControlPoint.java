package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Optional;
import net.minecraft.client.Minecraft;

/**
 * Port fiel de HudElementControlPoint (fisktag 1.7.10): barra de captura do ponto atual.
 * NOTA (1.21.1): os fundos/brilho em gradiente do Tessellator viram fills sólidos com os
 * mesmos alphas; o triângulo de brilho vira retângulo translúcido.
 */
public class HudElementControlPoint extends HudElement {
   private static final int TICKS_FADEIN = 6;
   private static final int TICKS_FADEOUT = 6;
   private ControlPoint point;
   private float timer;
   private float prevTimer;
   private float progress;
   private float prevProgress;
   private float changeRate;
   private float prevChangeRate;
   private float flashing;
   private float prevFlashing;

   public HudElementControlPoint(Minecraft mc) {
      super(mc);
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && this.point != null) {
         Optional<FiskTagConfig> config = FTMapData.get(this.mc.level).config();
         float t = SHRenderHelper.interpolate(this.timer, this.prevTimer);
         int redColor = config.map(ScoreTeam.RED::fromConfig).map(FTTeam::getUIColor).orElse(16777215);
         int blueColor = config.map(ScoreTeam.BLUE::fromConfig).map(FTTeam::getUIColor).orElse(16777215);
         int x = width / 2;
         int y = 74;
         float w = 140.0F * FiskMath.curve(t);
         float h = 26.0F;
         float balance = SHRenderHelper.interpolate(this.progress, this.prevProgress);
         this.setupAlpha();
         this.graphics.fill((int)(x - w), y, (int)(x + w), (int)(y + h), argb(0, Math.round(0.4F * t * 255.0F / 2.0F)));
         float y1 = y + this.fontHeight() + 3 + 1;
         float w1 = 100.0F;
         float h1 = h - y1 + y - 3.0F;
         float yAnim = (float)Math.pow(1.0F - FiskMath.curve(t), 2.0) * 10.0F;
         y1 -= yAnim;
         int a0 = Math.round(255.0F * t);
         int a1 = Math.round(160.0F * t);
         this.graphics.fill((int)(x - w1 - 2.0F), (int)(y1 - 6.0F), (int)(x + w1 + 2.0F), (int)(y1 + h1 + 2.0F), argb(0, Math.round(0.2F * t * 255.0F)));
         if (Math.abs(balance) >= 1.0F) {
            int c = balance > 0.0F ? redColor : blueColor;
            this.graphics.fillGradient((int)(x - w1), (int)y1, (int)(x + w1), (int)(y1 + h1), argb(c, a0), argb(SHRenderHelper.getHalfShadowColor(c), a1));
         } else {
            float w2 = w1 * (1.0F + balance);
            this.graphics.fillGradient((int)(x - w1), (int)y1, (int)(x - w1 + w2), (int)(y1 + h1), argb(redColor, a0), argb(SHRenderHelper.getHalfShadowColor(redColor), a1));
            w2 = w1 * (1.0F - balance);
            this.graphics.fillGradient((int)(x + w1 - w2), (int)y1, (int)(x + w1), (int)(y1 + h1), argb(blueColor, a0), argb(SHRenderHelper.getHalfShadowColor(blueColor), a1));
         }

         for (int i = -2; i <= 2; i++) {
            float x1 = x + w1 * i / 3.0F;
            float w2 = 0.5F;
            this.graphics.fill((int)(x1 - w2), (int)y1, (int)(x1 + w2) + 1, (int)(y1 + h1), argb(0, i == 0 ? a0 / 2 : a0 / 3));
         }

         float flash = SHRenderHelper.interpolate(this.flashing, this.prevFlashing);
         float rate = SHRenderHelper.interpolate(this.changeRate, this.prevChangeRate);
         float rate1 = 1.0F + (rate - 1.0F) / 2.0F;
         int a2 = Math.round(127.0F * Math.min(rate1, 1.0F) * t);
         float x1 = x + balance * w1;
         float w2 = 0.5F * rate;
         this.graphics.fill((int)(x1 - w2), (int)y1, (int)(x1 + w2) + 1, (int)(y1 + h1), argb(16777215, a0));
         y1--;
         h1 += 2.0F;
         w2 = 3.0F * rate1 + (float)Math.sin(Math.PI * flash / 2.0) * 0.3F * rate1;
         this.graphics.fill((int)(x1 - w2), (int)y1, (int)(x1 + w2) + 1, (int)(y1 + h1), argb(16777215, a2 / 2));
         int transparency = Math.round(255.0F * t) & 0xFF;
         if (transparency > 4) {
            this.graphics.pose().pushPose();
            this.graphics.pose().translate(0.0F, -yAnim * 0.75F, 0.0F);
            this.drawCentered(this.point.getLocalizedName(), x, y + 3, 16777215 | transparency << 24);
            this.graphics.pose().popPose();
         }

         this.resetColor();
         this.finishAlpha();
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      this.prevTimer = this.timer;
      this.prevProgress = this.progress;
      this.prevChangeRate = this.changeRate;
      this.prevFlashing = this.flashing;
      if (!this.mc.isPaused()) {
         Optional<ControlPoint> newPoint = FiskTagSession.get(this.mc.level)
            .map(FiskTagSession::getMatch)
            .flatMap(t -> t.controlPoints.stream().filter(p -> p.contains(this.mc.player)).findFirst());
         boolean flag = this.point == null;
         if (newPoint.isPresent()) {
            this.point = newPoint.get();
            if (this.timer < 1.0F) {
               this.timer = Math.min(this.timer + 0.16666667F, 1.0F);
            }
         } else if (this.timer <= 0.0F) {
            this.point = null;
         } else {
            this.timer = Math.max(this.timer - 0.16666667F, 0.0F);
         }

         if (this.point != null) {
            if (flag) {
               this.progress = this.prevProgress = this.point.getState().getProgress();
               this.changeRate = this.prevChangeRate = 0.0F;
            } else {
               this.progress = this.progress + (this.point.getState().getProgress() - this.progress) / 4.0F;
               this.changeRate = this.changeRate + (Math.max(Math.abs(this.prevProgress - this.progress) * 200.0F, 0.5F) - this.changeRate) / 3.0F;
            }

            this.flashing = (float)(this.flashing + Math.pow(1.0F + (this.changeRate - 1.0F) / 2.0F, 0.8F));
         }
      }
   }
}
