package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementScoreEvent extends HudElement {
   private static final int TICKS = 30;
   private static final int TICKS_FADEOUT = 3;
   private static final int TICKS_FADEIN = 3;
   private static final int MAX_COUNT = 6;
   private int pointTotal;
   private int ticks;
   private float timer;
   private float prevTimer;
   private final List<HudElementScoreEvent.PointAlert> alerts = new ArrayList<>();

   public HudElementScoreEvent(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      float t = SHRenderHelper.interpolate(this.timer, this.prevTimer);
      int transparency;
      if (!(t <= 0.0F) && (transparency = Math.round(255.0F * t) & 0xFF) > 4) {
         float x = width / 4 * 3;
         float y = height / 2 + 15;
         float scale = 1.0F;
         float t0 = Math.min((30 - this.ticks + partialTicks) / 3.0F, 1.0F);
         x -= MathHelper.func_76126_a((float)(Math.PI * t0 * 2.0)) * 1.0F;
         y -= MathHelper.func_76134_b((float)(Math.PI * t0)) * 2.0F;
         y -= this.ticks > 0 ? FiskMath.curve(t) * 5.0F : 5.0F;
         this.setupAlpha();
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, 0.0F);
         if (this.mc.field_71474_y.field_74335_Z == 0) {
            scale *= 0.75F;
            GL11.glScalef(scale, scale, scale);
         }

         GL11.glTranslatef(-40.0F, 0.0F, 0.0F);
         String s = (this.pointTotal < 0 ? "" : "+") + SHFormatHelper.formatNumber(this.pointTotal);
         int c = this.pointTotal < 0 ? 13828127 : 16767052;
         this.func_73731_b(this.mc.field_71466_p, s, -this.mc.field_71466_p.func_78256_a(s), 0, c | transparency << 24);
         scale = 0.75F;
         GL11.glScalef(scale, scale, scale);
         float offset = 0.0F;
         int h = this.mc.field_71466_p.field_78288_b;

         for (int i = this.alerts.size() - 1; i >= 0; i--) {
            HudElementScoreEvent.PointAlert alert = this.alerts.get(i);
            float t1 = FiskMath.curve(alert.getTimer());
            int tr = Math.round(255.0F * t * t1) & 0xFF;
            if (tr > 4) {
               c = alert.event.amount < 0 ? 13828127 : 16777215;
               s = alert.event.getLocalizedName();
               this.func_73731_b(this.mc.field_71466_p, s, 6, 1, c | tr << 24);
               GL11.glTranslatef(0.0F, this.ticks > 0 && this.timer < 1.0F ? h : h * t1, 0.0F);
            }
         }

         GL11.glPopMatrix();
         this.finishAlpha();
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         this.prevTimer = this.timer;

         for (int i = 0; i < this.alerts.size(); i++) {
            HudElementScoreEvent.PointAlert message = this.alerts.get(i);
            if (i + 6 < this.alerts.size()) {
               message.exit();
            }

            if (message.tick()) {
               this.alerts.remove(i);
               i--;
            }
         }

         if (this.ticks > 0) {
            this.ticks--;
         }

         if (this.ticks > 0 && this.timer < 1.0F) {
            this.timer = Math.min(this.timer + 0.33333334F, 1.0F);
         } else if (this.ticks <= 0 && this.timer > 0.0F && (this.timer -= 0.33333334F) <= 0.0F) {
            this.timer = 0.0F;
         }

         if (this.timer <= 0.0F) {
            this.pointTotal = 0;
            this.alerts.clear();
         }
      }
   }

   public void add(ScoreEvent event) {
      this.ticks = 30;
      this.pointTotal = this.pointTotal + event.amount;
      this.alerts.add(new HudElementScoreEvent.PointAlert(event));
   }

   public static void addAlert(ScoreEvent event) {
      ClientProxyFT.GUI_OVERLAY.hudScoreEvent.add(event);
   }

   private class PointAlert {
      private float timer;
      private float prevTimer;
      private boolean finished;
      private final ScoreEvent event;

      public PointAlert(ScoreEvent event) {
         this.event = event;
      }

      private float getTimer() {
         return SHRenderHelper.interpolate(this.timer, this.prevTimer);
      }

      private boolean tick() {
         this.prevTimer = this.timer;
         if (this.finished) {
            this.timer -= 0.2F;
         } else if (this.timer < 1.0F
            && (this.timer = this.timer + 1.0F / (HudElementScoreEvent.this.timer < 1.0F && HudElementScoreEvent.this.ticks > 0 ? 3 : 5)) >= 1.0F) {
            this.timer = 1.0F;
         }

         return this.timer < 0.0F;
      }

      private void exit() {
         this.finished = true;
      }
   }
}
