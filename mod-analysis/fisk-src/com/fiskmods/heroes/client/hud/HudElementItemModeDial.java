package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.item.mode.ModeState;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementItemModeDial extends HudElement {
   private final float[] highlight;
   private final float[] prevHighlight;
   public float fadeTimer;
   public float prevFadeTimer;
   private float scroll;
   private float prevScroll;
   private int selectedSlot;
   public int scrollCooldown;
   private final ModeState state;

   public HudElementItemModeDial(Minecraft mc, ModeState state) {
      super(mc);
      this.state = state;
      this.highlight = new float[state.size()];
      this.prevHighlight = new float[this.highlight.length];
   }

   @Override
   public void updateTick() {
      this.prevScroll = this.scroll;
      this.prevFadeTimer = this.fadeTimer;

      for (int i = 0; i < this.highlight.length; i++) {
         this.prevHighlight[i] = this.highlight[i];
         this.highlight[i] = this.highlight[i] - (this.highlight[i] - (i == this.selectedSlot ? 1 : 0)) / 4.0F;
      }

      if (this.scrollCooldown > 0) {
         this.scrollCooldown--;
      }

      this.scroll = this.scroll - (this.scroll - this.selectedSlot) / 4.0F;
      if (this.state.test(this.mc.field_71439_g, this.mc.field_71439_g.func_70694_bm())) {
         this.selectedSlot = this.state.getIndex(this.mc.field_71439_g.func_70694_bm());
         if (this.fadeTimer < 1.0F) {
            this.fadeTimer = Math.min(this.fadeTimer + 0.5F, 1.0F);
         }
      } else if (this.fadeTimer > 0.0F) {
         this.fadeTimer = Math.max(this.fadeTimer - 0.5F, 0.0F);
      }
   }

   public float getHighlight(int i) {
      return this.highlight != null && i < this.highlight.length ? SHRenderHelper.interpolate(this.highlight[i], this.prevHighlight[i]) : 0.0F;
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && (this.fadeTimer > 0.0F || this.prevFadeTimer > 0.0F)) {
         float fade = SHRenderHelper.interpolate(this.fadeTimer, this.prevFadeTimer);
         if (this.prevFadeTimer <= 0.0F) {
            this.scroll = this.prevScroll = this.selectedSlot;

            for (int i = 0; i < this.highlight.length; i++) {
               this.highlight[i] = this.prevHighlight[i] = i == this.selectedSlot ? 1.0F : 0.0F;
            }
         }

         int size = this.state.size();
         int size2 = MathHelper.func_76123_f(size * 1.5F);
         float angleIncr = 360.0F / size2;
         float offset = angleIncr * -(0.5F + SHRenderHelper.interpolate(this.scroll, this.prevScroll));
         float radius = 60.0F * fade;
         float r1 = radius;
         float r0 = r1 / 2.0F;
         GL11.glPushMatrix();
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         GL11.glTranslatef(width / 2 + 80, height / 2, 0.0F);
         GL11.glRotatef(80.0F, 0.0F, 1.0F, 0.0F);
         GL11.glDepthMask(false);
         this.setupAlpha();

         for (int i = 0; i < size2; i++) {
            float hl = this.getHighlight(i);
            SHRenderHelper.setGlColor(SHRenderHelper.fade(0, this.state.color, hl), 0.15F + hl * 0.4F);
            GL11.glBegin(7);

            for (float f = angleIncr; f > 0.0F; f--) {
               float rad0 = (float)Math.toRadians(offset + f + i * angleIncr - 1.0F);
               float rad1 = (float)Math.toRadians(offset + f + i * angleIncr);
               GL11.glVertex2f(MathHelper.func_76134_b(rad1) * r0, MathHelper.func_76126_a(rad1) * r0);
               GL11.glVertex2f(MathHelper.func_76134_b(rad1) * r1, MathHelper.func_76126_a(rad1) * r1);
               GL11.glVertex2f(MathHelper.func_76134_b(rad0) * r1, MathHelper.func_76126_a(rad0) * r1);
               GL11.glVertex2f(MathHelper.func_76134_b(rad0) * r0, MathHelper.func_76126_a(rad0) * r0);
            }

            GL11.glEnd();
         }

         GL11.glShadeModel(7424);
         GL11.glEnable(3553);

         for (int i = 0; i < size; i++) {
            float hl = this.getHighlight(i);
            float scale = 2.0F * (0.75F + hl * 0.25F) * fade;
            int opacity = Math.round(255.0F * hl * fade);
            float angle = (float)Math.toRadians(offset + (i + 0.5F) * angleIncr);
            double xPos = MathHelper.func_76134_b(angle) * radius;
            double yPos = MathHelper.func_76126_a(angle) * radius;
            int x = (int)(xPos * 0.75);
            int y = (int)(yPos * 0.75);
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, 0.0F);
            GL11.glRotatef(-80.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-hl * 16.0F, 0.0F, 300.0F);
            if (opacity > 3) {
               String s = I18n.func_135052_a(this.state.get(i).toString(), new Object[0]);
               this.func_73731_b(this.mc.field_71466_p, s, 8 - this.mc.field_71466_p.func_78256_a(s), 19, 16777215 | opacity << 24);
            }

            GL11.glScalef(scale, scale, scale);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F + hl * 0.7F);
            this.mc.func_110434_K().func_110577_a(ICONS);
            this.func_73729_b(-9, -9, this.state.iconX + i * 18, this.state.iconY, 18, 18);
            GL11.glPopMatrix();
         }

         this.finishAlpha();
         GL11.glDepthMask(true);
         GL11.glPopMatrix();
      }

      return true;
   }
}
