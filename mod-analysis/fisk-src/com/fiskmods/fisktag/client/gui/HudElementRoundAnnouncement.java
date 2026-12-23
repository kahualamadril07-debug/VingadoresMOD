package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.Animator;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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
         float transition = MathHelper.func_76134_b((float)(Math.PI * this.mapFadeOut.interp()));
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
      Tessellator tessellator = Tessellator.field_78398_a;
      String s = this.gamemode.getLocalizedName();
      int y0 = height / 2 - 60;
      int x = width / 2;
      float y = y0;
      float w = this.mc.field_71466_p.func_78256_a(s) / 2;
      float h = this.mc.field_71466_p.field_78288_b;
      int scale0 = 3;
      float f = this.gamemodeFadeIn.interp();
      float f1 = f < 0.875F ? FiskMath.curve((float)Math.log10(1.0F + f * 9.0F / 0.875F)) : -MathHelper.func_76126_a((float)((Math.PI * 4) * f));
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
      tessellator.func_78382_b();
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y + h, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, this.field_73735_i);
      tessellator.func_78377_a(x, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x - w, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y + h, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, 0);
      tessellator.func_78377_a(x + w, y + h, this.field_73735_i);
      tessellator.func_78377_a(x + w, y, this.field_73735_i);
      tessellator.func_78370_a(0, 0, 0, a1);
      tessellator.func_78377_a(x, y, this.field_73735_i);
      tessellator.func_78381_a();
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
         this.func_73732_a(this.mc.field_71466_p, s, 0, 0, c);
         GL11.glTranslatef(0.0F, -4.0F * f1, 0.0F);
         GL11.glScalef(f10, f10, f10);
         this.func_73732_a(this.mc.field_71466_p, s, 0, 0, c);
         GL11.glPopMatrix();
         if (f3 > 0.0F) {
            s = I18n.func_135052_a(this.gamemode.getUnlocalizedName() + ".desc", new Object[0]);
            float scale1 = 1.5F;
            int w1 = Math.round(this.mc.field_71466_p.func_78256_a(s) * FiskMath.curve(f3) * scale1);
            if (w1 > 0) {
               GL11.glPushMatrix();
               GL11.glTranslatef(x, y + this.mc.field_71466_p.field_78288_b * scale0 + 8.0F, 0.0F);
               GL11.glScalef(scale1, scale1, scale1);
               SHRenderHelper.startGlScissor(x - w1, 0.0F, w1 * 2, height);
               this.func_73732_a(this.mc.field_71466_p, s, 0, 0, 16777215 | a2 << 24);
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
         String author = I18n.func_135052_a("fisktag.ingame.author", new Object[]{this.authorName});
         int x = width / 2;
         int y = height / 2 - 60;
         int scale1 = 3;
         float scale2 = 2.0F;
         int titleW = this.mc.field_71466_p.func_78256_a(this.mapName);
         int authorW = this.mc.field_71466_p.func_78256_a(author);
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
         this.func_73731_b(this.mc.field_71466_p, this.mapName, 0, 0, -1);
         GL11.glPopMatrix();
         if (t < 1.0F) {
            SHRenderHelper.startGlScissor(x - Math.round(titleW / 2 * scale1 * t), 0.0F, width, height);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(titleW / 2 * scale1 * (t * 2.0F - 1.0F), this.mc.field_71466_p.field_78288_b * scale1, 0.0F);
         GL11.glScalef(scale2, scale2, scale2);
         this.func_73731_b(this.mc.field_71466_p, EnumChatFormatting.GOLD + author, -authorW, 0, -1);
         GL11.glPopMatrix();
         if (t < 1.0F) {
            SHRenderHelper.endGlScissor();
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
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
