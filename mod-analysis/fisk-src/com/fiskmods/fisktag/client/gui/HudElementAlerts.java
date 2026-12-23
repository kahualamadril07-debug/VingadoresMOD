package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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
      if (!this.mc.func_147113_T()) {
         this.alerts.removeIf(rec$ -> rec$.tick());
      }
   }

   public void alert(int color, String topText, String bottomText) {
      this.alerts.forEach(rec$ -> rec$.exit());
      this.alerts.add(new HudElementAlerts.Alert(color, topText, bottomText));
   }

   public static void addAlert(int color, String topText, String bottomText) {
      ClientProxyFT.GUI_OVERLAY.hudAlerts.alert(color, topText, bottomText);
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
         Tessellator tessellator = Tessellator.field_78398_a;
         int x = width / 2;
         int y = 60;
         float t = this.getTimer();
         int alpha = Math.round(255.0F * t) & 0xFF;
         String top = I18n.func_135052_a(this.topText, new Object[0]);
         String bottom = I18n.func_135052_a(this.bottomText, new Object[0]);
         float offset = Math.max(HudElementAlerts.this.mc.field_71466_p.func_78256_a(top) * 1.5F, HudElementAlerts.this.mc.field_71466_p.func_78256_a(bottom))
               / 2.0F
            + 8.0F;
         float w = (85.0F + offset) * FiskMath.curve(t);
         float h = 20.0F;
         HudElementAlerts.this.setupAlpha();
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.func_78382_b();
         tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.3F * t);
         tessellator.func_78377_a(x, y + h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.0F);
         tessellator.func_78377_a(x - w, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x - w, y + h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x + w, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.3F * t);
         tessellator.func_78377_a(x, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x, y + h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.0F);
         tessellator.func_78377_a(x + w, y + h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78381_a();
         float f1 = FiskMath.curve(Math.min(t * 1.25F, 1.0F));
         float f2 = FiskMath.curve(Math.max(t * 1.25F - 0.25F, 0.0F));
         float offset1 = offset - MathHelper.func_76126_a((float)(Math.PI * (this.ticks + partialTicks) / 60.0 * 4.0)) * 4.0F + 2.0F;
         offset -= MathHelper.func_76126_a((float)(Math.PI * (this.ticks + partialTicks) / 60.0 * 4.0 + 0.6F)) * 4.0F + 2.0F;
         int a0 = Math.round(255.0F * t);
         int a1 = Math.round(220.0F * t);
         int c0 = SHRenderHelper.getHalfShadowColor(this.color);
         int c1 = SHRenderHelper.blend(this.color, c0, 0.5F);
         tessellator.func_78382_b();
         this.renderArrow(x - 72 - offset + 55.0F * f1, y, 6.0F, 13.0F, 10.0F, c0, c1, a0, a1);
         this.renderArrow(x - 72 - offset1 + 39.0F * f2, y, 4.0F, 13.0F, 10.0F, c0, c1, a0, a1);
         this.renderArrow(x + 72 + offset - 55.0F * f1, y, 6.0F, 13.0F, -10.0F, c0, c1, a0, a1);
         this.renderArrow(x + 72 + offset1 - 39.0F * f2, y, 4.0F, 13.0F, -10.0F, c0, c1, a0, a1);
         tessellator.func_78381_a();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         if (alpha > 4) {
            GL11.glPushMatrix();
            HudElementAlerts.this.func_73732_a(HudElementAlerts.this.mc.field_71466_p, EnumChatFormatting.GRAY + bottom, x, y + 4, 16777215 | alpha << 24);
            GL11.glTranslatef(x, y - 12, 0.0F);
            GL11.glScalef(1.5F, 1.5F, 1.5F);
            HudElementAlerts.this.func_73732_a(
               HudElementAlerts.this.mc.field_71466_p, I18n.func_135052_a(this.topText, new Object[0]), 0, 0, this.color | alpha << 24
            );
            GL11.glPopMatrix();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         HudElementAlerts.this.finishAlpha();
      }

      private void renderArrow(float x, float y, float w, float h, float offset, int c0, int c1, int a0, int a1) {
         int a2 = (a0 + a1) / 2;
         Tessellator tessellator = Tessellator.field_78398_a;
         tessellator.func_78384_a(c1, a2);
         tessellator.func_78377_a(x + w + offset, y, HudElementAlerts.this.field_73735_i);
         tessellator.func_78384_a(this.color, a0);
         tessellator.func_78377_a(x + w, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x - w, y - h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78384_a(c1, a2);
         tessellator.func_78377_a(x - w + offset, y, HudElementAlerts.this.field_73735_i);
         tessellator.func_78384_a(c0, a1);
         tessellator.func_78377_a(x + w, y + h, HudElementAlerts.this.field_73735_i);
         tessellator.func_78384_a(c1, a2);
         tessellator.func_78377_a(x + w + offset, y, HudElementAlerts.this.field_73735_i);
         tessellator.func_78377_a(x - w + offset, y, HudElementAlerts.this.field_73735_i);
         tessellator.func_78384_a(c0, a1);
         tessellator.func_78377_a(x - w, y + h, HudElementAlerts.this.field_73735_i);
      }
   }
}
