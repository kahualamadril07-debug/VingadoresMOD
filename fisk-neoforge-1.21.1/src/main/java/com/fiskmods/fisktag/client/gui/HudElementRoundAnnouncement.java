package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Animator;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementRoundAnnouncement (fisktag 1.7.10): anúncio de mapa/modo da rodada.
 * NOTA (1.21.1): o fundo em gradiente horizontal vira fill com alpha médio; os
 * startGlScissor viram o scissor do GuiGraphics (mesmas coordenadas de tela).
 */
public class HudElementRoundAnnouncement extends HudElement {
   private final Animator animator = Animator.create().delay(40);
   private final Animator.Stage mapFadeIn = this.animator.stage(26);
   private final Animator.Stage mapFadeOut = this.animator.delay(40).stage(10);
   private final Animator.Stage gamemodeFadeIn = this.animator.delay(-6).stage(16);
   private final Animator.Stage gamemodeFadeIn2 = this.animator.delay(-1).stage(10);
   private final Animator.Stage gamemodeFadeIn3 = this.animator.delay(10).stage(16);
   private final Animator.Stage gamemodeFadeOut = this.animator.delay(40).stage(10);
   private String mapName;
   private String authorName;
   private Gamemode gamemode;

   public HudElementRoundAnnouncement(Minecraft mc) {
      super(mc);
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && this.animator.isInProgress()) {
         float transition = Mth.cos((float)(Math.PI * this.mapFadeOut.interp()));
         this.graphics.pose().pushPose();
         if (transition > 0.0F) {
            this.drawMapInfo(width, height, transition);
         } else {
            this.drawGamemodeInfo(width, height, -transition);
         }

         this.graphics.pose().popPose();
         return true;
      } else {
         return true;
      }
   }

   public void drawGamemodeInfo(int width, int height, float transition) {
      String s = this.gamemode.getLocalizedName();
      int y0 = height / 2 - 60;
      int x = width / 2;
      float y = y0;
      float w = this.stringWidth(s) / 2;
      float h = this.fontHeight();
      int scale0 = 3;
      float f = this.gamemodeFadeIn.interp();
      float f1 = f < 0.875F ? FiskMath.curve((float)Math.log10(1.0F + f * 9.0F / 0.875F)) : -Mth.sin((float)((Math.PI * 4) * f));
      float scale = scale0 + f1;
      int a1 = 50;
      float f2 = this.gamemodeFadeIn2.interp();
      float f3 = this.gamemodeFadeIn3.interp();
      float f4 = (float)(f3 == 1.0F ? 1.0 : 1.0 - Math.pow(2.0, -f3 * 10.0F));
      float margin = 2.5F - 1.5F * f4;
      a1 = (int)(a1 * (2.0F - FiskMath.curve(f2)));
      w = (w + 10.0F) * (float)(f2 == 1.0F ? 1.0 : 1.0 - Math.pow(2.0, -f2 * 10.0F));
      w += 20.0F * f4;
      h += margin * 2.0F;
      y -= margin * scale0;
      w *= scale0;
      h *= scale0;
      float fadeOut = FiskMath.curve(1.0F - this.gamemodeFadeOut.interp());
      if (fadeOut < 1.0F) {
         a1 = (int)(a1 * fadeOut);
      }

      this.setupAlpha();
      this.graphics.fill((int)(x - w), (int)y, (int)(x + w), (int)(y + h), argb(0, a1 / 2));
      float f10 = 1.0F + f1 * 0.2F;
      int c = SHRenderHelper.blend(-1862270977, -21999, f < 0.875F ? 0.0F : 1.0F - f1);
      int a2 = Math.round(255.0F * fadeOut);
      y += (margin - 5.0F * f1) * scale0;
      if (a2 > 4) {
         if (fadeOut < 1.0F) {
            c &= 16777215;
            c |= a2 << 24;
         }

         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x, y - 10.0F * f1, 0.0F);
         this.graphics.pose().scale(transition * scale, scale, 1.0F);
         this.drawCentered(s, 0, 0, c);
         this.graphics.pose().translate(0.0F, -4.0F * f1, 0.0F);
         this.graphics.pose().scale(f10, f10, 1.0F);
         this.drawCentered(s, 0, 0, c);
         this.graphics.pose().popPose();
         if (f3 > 0.0F) {
            s = I18n.get(this.gamemode.getUnlocalizedName() + ".desc");
            float scale1 = 1.5F;
            int w1 = Math.round(this.stringWidth(s) * FiskMath.curve(f3) * scale1);
            if (w1 > 0) {
               this.graphics.pose().pushPose();
               this.graphics.pose().translate(x, y + this.fontHeight() * scale0 + 8.0F, 0.0F);
               this.graphics.pose().scale(scale1, scale1, 1.0F);
               this.graphics.enableScissor(x - w1, 0, x + w1, height);
               this.drawCentered(s, 0, 0, 16777215 | a2 << 24);
               this.graphics.disableScissor();
               this.graphics.pose().popPose();
            }
         }
      }

      this.finishAlpha();
   }

   public void drawMapInfo(int width, int height, float transition) {
      float t = this.mapFadeIn.interp();
      if (!(t <= 0.0F)) {
         String author = I18n.get("fisktag.ingame.author", this.authorName);
         int x = width / 2;
         int y = height / 2 - 60;
         int scale1 = 3;
         float scale2 = 2.0F;
         int titleW = this.stringWidth(this.mapName);
         int authorW = this.stringWidth(author);
         t = (float)(1.0 - Math.pow(1.0F - t, 5.0));
         if (t == 0.0F && transition != 1.0F) {
            t = 1.0F;
         }

         if (authorW * scale2 > titleW * scale1) {
            scale2 /= authorW * scale2 / (titleW * scale1);
         }

         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x, y, 0.0F);
         this.graphics.pose().scale(transition, 1.0F, 1.0F);
         if (t < 1.0F) {
            this.graphics.enableScissor(0, 0, x - titleW / 2 * scale1 + Math.round((1.0F + t) * titleW / 2.0F * scale1), height);
         }

         this.graphics.pose().pushPose();
         this.graphics.pose().translate(-titleW / 2 * scale1 * t, 0.0F, 0.0F);
         this.graphics.pose().scale(scale1, scale1, 1.0F);
         this.drawString(this.mapName, 0, 0, -1);
         this.graphics.pose().popPose();
         if (t < 1.0F) {
            this.graphics.enableScissor(x - Math.round(titleW / 2 * scale1 * t), 0, width, height);
         }

         this.graphics.pose().pushPose();
         this.graphics.pose().translate(titleW / 2 * scale1 * (t * 2.0F - 1.0F), this.fontHeight() * scale1, 0.0F);
         this.graphics.pose().scale(scale2, scale2, 1.0F);
         this.drawString(ChatFormatting.GOLD + author, -authorW, 0, -1);
         this.graphics.pose().popPose();
         if (t < 1.0F) {
            this.graphics.disableScissor();
         }

         this.graphics.pose().popPose();
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         this.animator.advance();
      }
   }

   public void start(String mapName, String authorName, Gamemode gamemode) {
      this.mapName = mapName;
      this.authorName = authorName;
      this.gamemode = gamemode;
      this.animator.start();
   }

   public static void startAnnouncement(String mapName, String authorName, Gamemode gamemode) {
      ClientProxyFT.GUI_OVERLAY.hudRoundAnnouncement.start(mapName, authorName, gamemode);
   }
}
