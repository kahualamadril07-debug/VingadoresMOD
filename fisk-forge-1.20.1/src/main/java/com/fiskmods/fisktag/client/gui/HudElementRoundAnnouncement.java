package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Animator;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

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

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && this.animator.isInProgress()) {
         float transition = Mth.cos((float)(Math.PI * this.mapFadeOut.interp()));
         GL11.glPushMatrix();
         if (transition > 0.0F) {
            this.drawMapInfo(width, height, transition);
         } else {
            this.drawGamemodeInfo(width, height, -transition);
         }

         GL11.glPopMatrix();
         return true;
      } else {
         return true;
      }
   }

   public void drawGamemodeInfo(int width, int height, float transition) {
      Tessellator tessellator = Tessellator.instance;
      String s = this.gamemode.getLocalizedName();
      int y0 = height / 2 - 60;
      int x = width / 2;
      float y = y0;
      float w = this.mc.fontRendererObj.getStringWidth(s) / 2;
      float h = this.mc.fontRendererObj.FONT_HEIGHT;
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
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y + h, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, this.zLevel);
      tessellator.addVertex(x, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x + w, y + h, this.zLevel);
      tessellator.addVertex(x + w, y, this.zLevel);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y, this.zLevel);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      float f10 = 1.0F + f1 * 0.2F;
      int c = SHRenderHelper.blend(-1862270977, -21999, f < 0.875F ? 0.0F : 1.0F - f1);
      int a2 = Math.round(255.0F * fadeOut);
      y += (margin - 5.0F * f1) * scale0;
      if (a2 > 4) {
         if (fadeOut < 1.0F) {
            c &= 16777215;
            c |= a2 << 24;
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(x, y - 10.0F * f1, 0.0F);
         GL11.glScalef(transition * scale, scale, scale);
         this.drawCenteredString(this.mc.fontRendererObj, s, 0, 0, c);
         GL11.glTranslatef(0.0F, -4.0F * f1, 0.0F);
         GL11.glScalef(f10, f10, f10);
         this.drawCenteredString(this.mc.fontRendererObj, s, 0, 0, c);
         GL11.glPopMatrix();
         if (f3 > 0.0F) {
            s = I18n.format(this.gamemode.getUnlocalizedName() + ".desc", new Object[0]);
            float scale1 = 1.5F;
            int w1 = Math.round(this.mc.fontRendererObj.getStringWidth(s) * FiskMath.curve(f3) * scale1);
            if (w1 > 0) {
               GL11.glPushMatrix();
               GL11.glTranslatef(x, y + this.mc.fontRendererObj.FONT_HEIGHT * scale0 + 8.0F, 0.0F);
               GL11.glScalef(scale1, scale1, scale1);
               SHRenderHelper.startGlScissor(x - w1, 0.0F, w1 * 2, height);
               this.drawCenteredString(this.mc.fontRendererObj, s, 0, 0, 16777215 | a2 << 24);
               SHRenderHelper.endGlScissor();
               GL11.glPopMatrix();
            }
         }
      }

      this.finishAlpha();
   }

   public void drawMapInfo(int width, int height, float transition) {
      float t = this.mapFadeIn.interp();
      if (!(t <= 0.0F)) {
         String author = I18n.format("fisktag.ingame.author", new Object[]{this.authorName});
         int x = width / 2;
         int y = height / 2 - 60;
         int scale1 = 3;
         float scale2 = 2.0F;
         int titleW = this.mc.fontRendererObj.getStringWidth(this.mapName);
         int authorW = this.mc.fontRendererObj.getStringWidth(author);
         t = (float)(1.0 - Math.pow(1.0F - t, 5.0));
         if (t == 0.0F && transition != 1.0F) {
            t = 1.0F;
         }

         if (authorW * scale2 > titleW * scale1) {
            scale2 /= authorW * scale2 / (titleW * scale1);
         }

         GL11.glTranslatef(x, y, 0.0F);
         GL11.glScalef(transition, 1.0F, 1.0F);
         if (t < 1.0F) {
            SHRenderHelper.startGlScissor(0.0F, 0.0F, x - titleW / 2 * scale1 + Math.round((1.0F + t) * titleW / 2.0F * scale1), height);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(-titleW / 2 * scale1 * t, 0.0F, 0.0F);
         GL11.glScalef(scale1, scale1, scale1);
         this.drawString(this.mc.fontRendererObj, this.mapName, 0, 0, -1);
         GL11.glPopMatrix();
         if (t < 1.0F) {
            SHRenderHelper.startGlScissor(x - Math.round(titleW / 2 * scale1 * t), 0.0F, width, height);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(titleW / 2 * scale1 * (t * 2.0F - 1.0F), this.mc.fontRendererObj.FONT_HEIGHT * scale1, 0.0F);
         GL11.glScalef(scale2, scale2, scale2);
         this.drawString(this.mc.fontRendererObj, EnumChatFormatting.GOLD + author, -authorW, 0, -1);
         GL11.glPopMatrix();
         if (t < 1.0F) {
            SHRenderHelper.endGlScissor();
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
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
