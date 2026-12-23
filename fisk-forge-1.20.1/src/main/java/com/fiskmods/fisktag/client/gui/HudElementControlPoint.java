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
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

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

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && this.point != null) {
         Optional<FiskTagConfig> config = FTMapData.get(this.mc.theWorld).config();
         Tessellator tessellator = Tessellator.instance;
         float t = SHRenderHelper.interpolate(this.timer, this.prevTimer);
         ScoreTeam team = this.point.getState().getCaptureTeam();
         int redColor = config.map(ScoreTeam.RED::fromConfig).map(FTTeam::getUIColor).orElse(16777215);
         int blueColor = config.map(ScoreTeam.BLUE::fromConfig).map(FTTeam::getUIColor).orElse(16777215);
         if (team != ScoreTeam.RED) {
            int color = team == ScoreTeam.BLUE ? blueColor : 16777215;
         }

         int x = width / 2;
         int y = 74;
         float w = 140.0F * FiskMath.curve(t);
         float h = 26.0F;
         float balance = SHRenderHelper.interpolate(this.progress, this.prevProgress);
         int textPad = 3;
         this.setupAlpha();
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.4F * t);
         tessellator.addVertex(x, y + h, this.zLevel);
         tessellator.addVertex(x, y, this.zLevel);
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
         tessellator.addVertex(x - w, y, this.zLevel);
         tessellator.addVertex(x - w, y + h, this.zLevel);
         tessellator.addVertex(x + w, y, this.zLevel);
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.4F * t);
         tessellator.addVertex(x, y, this.zLevel);
         tessellator.addVertex(x, y + h, this.zLevel);
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.0F);
         tessellator.addVertex(x + w, y + h, this.zLevel);
         float y1 = y + this.mc.fontRendererObj.FONT_HEIGHT + 3 + 1;
         float w1 = 100.0F;
         float h1 = h - y1 + y - 3.0F;
         float yAnim = (float)Math.pow(1.0F - FiskMath.curve(t), 2.0) * 10.0F;
         y1 -= yAnim;
         int a0 = Math.round(255.0F * t);
         int a1 = Math.round(160.0F * t);
         tessellator.addVertex(x + w1 + 2.0F, y1 - 6.0F, this.zLevel);
         tessellator.addVertex(x - w1 - 2.0F, y1 - 6.0F, this.zLevel);
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.2F * t);
         tessellator.addVertex(x - w1 - 2.0F, y1 + h1 + 2.0F, this.zLevel);
         tessellator.addVertex(x + w1 + 2.0F, y1 + h1 + 2.0F, this.zLevel);
         if (Math.abs(balance) >= 1.0F) {
            int c = balance > 0.0F ? redColor : blueColor;
            tessellator.setColorRGBA_I(c, a0);
            tessellator.addVertex(x + w1, y1, this.zLevel);
            tessellator.addVertex(x - w1, y1, this.zLevel);
            tessellator.setColorRGBA_I(SHRenderHelper.getHalfShadowColor(c), a1);
            tessellator.addVertex(x - w1, y1 + h1, this.zLevel);
            tessellator.addVertex(x + w1, y1 + h1, this.zLevel);
         } else {
            float w2 = w1 * (1.0F + balance);
            tessellator.setColorRGBA_I(redColor, a0);
            tessellator.addVertex(x - w1 + w2, y1, this.zLevel);
            tessellator.addVertex(x - w1, y1, this.zLevel);
            tessellator.setColorRGBA_I(SHRenderHelper.getHalfShadowColor(redColor), a1);
            tessellator.addVertex(x - w1, y1 + h1, this.zLevel);
            tessellator.addVertex(x - w1 + w2, y1 + h1, this.zLevel);
            w2 = w1 * (1.0F - balance);
            tessellator.setColorRGBA_I(blueColor, a0);
            tessellator.addVertex(x + w1, y1, this.zLevel);
            tessellator.addVertex(x + w1 - w2, y1, this.zLevel);
            tessellator.setColorRGBA_I(SHRenderHelper.getHalfShadowColor(blueColor), a1);
            tessellator.addVertex(x + w1 - w2, y1 + h1, this.zLevel);
            tessellator.addVertex(x + w1, y1 + h1, this.zLevel);
         }

         int markers = 2;

         for (int i = -2; i <= 2; i++) {
            float x1 = x + w1 * i / 3.0F;
            float w2 = 0.5F;
            int c = 0;
            tessellator.setColorRGBA_I(0, 0);
            tessellator.addVertex(x1 + w2, y1, this.zLevel);
            tessellator.addVertex(x1 - w2, y1, this.zLevel);
            tessellator.setColorRGBA_I(0, i == 0 ? a0 / 2 : a0 / 3);
            tessellator.addVertex(x1 - w2, y1 + h1, this.zLevel);
            tessellator.addVertex(x1 + w2, y1 + h1, this.zLevel);
         }

         float flash = SHRenderHelper.interpolate(this.flashing, this.prevFlashing);
         float rate = SHRenderHelper.interpolate(this.changeRate, this.prevChangeRate);
         float rate1 = 1.0F + (rate - 1.0F) / 2.0F;
         int a2 = Math.round(127.0F * Math.min(rate1, 1.0F) * t);
         float x1 = x + balance * w1;
         float w2 = 0.5F * rate;
         tessellator.setColorRGBA_I(16777215, a0);
         tessellator.addVertex(x1 + w2, y1, this.zLevel);
         tessellator.addVertex(x1 - w2, y1, this.zLevel);
         tessellator.addVertex(x1 - w2, y1 + h1, this.zLevel);
         tessellator.addVertex(x1 + w2, y1 + h1, this.zLevel);
         y1--;
         h1 += 2.0F;
         w2 = 3.0F * rate1 + (float)Math.sin(Math.PI * flash / 2.0) * 0.3F * rate1;
         tessellator.setColorRGBA_I(16777215, a2);
         tessellator.addVertex(x1, y1, this.zLevel);
         tessellator.setColorRGBA_I(16777215, 0);
         tessellator.addVertex(x1 - w2, y1, this.zLevel);
         tessellator.addVertex(x1 - w2, y1 + h1, this.zLevel);
         tessellator.setColorRGBA_I(16777215, a2);
         tessellator.addVertex(x1, y1 + h1, this.zLevel);
         tessellator.setColorRGBA_I(16777215, 0);
         tessellator.addVertex(x1 + w2, y1, this.zLevel);
         tessellator.setColorRGBA_I(16777215, a2);
         tessellator.addVertex(x1, y1, this.zLevel);
         tessellator.addVertex(x1, y1 + h1, this.zLevel);
         tessellator.setColorRGBA_I(16777215, 0);
         tessellator.addVertex(x1 + w2, y1 + h1, this.zLevel);
         tessellator.draw();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         int transparency = Math.round(255.0F * t) & 0xFF;
         if (transparency > 4) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -yAnim * 0.75F, 0.0F);
            this.drawCenteredString(this.mc.fontRendererObj, this.point.getLocalizedName(), x, y + 3, 16777215 | transparency << 24);
            GL11.glPopMatrix();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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
      if (!this.mc.isGamePaused()) {
         Optional<ControlPoint> newPoint = FiskTagSession.get(this.mc.theWorld)
            .map(FiskTagSession::getMatch)
            .flatMap(t -> t.controlPoints.stream().filter(p -> p.contains(this.mc.thePlayer)).findFirst());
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
