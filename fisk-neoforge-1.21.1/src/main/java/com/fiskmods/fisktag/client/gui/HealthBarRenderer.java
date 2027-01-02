package com.fiskmods.fisktag.client.gui;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.fiskmods.fisktag.FiskTagHealthProvider;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * Port fiel de HealthBarRenderer (fisktag 1.7.10): barra de vida/armadura customizada da partida.
 * NOTA (1.21.1): os quads em paralelogramo (lean) e o fundo em gradiente horizontal do
 * Tessellator viram fills/gradientes verticais do GuiGraphics nas mesmas posições.
 */
public class HealthBarRenderer {
   private static final Minecraft MC = Minecraft.getInstance();
   private final List<HealthBarRenderer.HealthTick> healthTicks = new ArrayList<>();
   private int health;
   private int prevHealth;
   private int maxHealth;
   private int armor;
   private int prevArmor;
   private int maxArmor;
   private int healthLost;
   private int armorLost;
   private int totalLostTime;
   private float damageTaken;
   private float prevDamageTaken;
   private float healthAmount;
   private float armorAmount;
   private float totalAmount;
   private float prevTotalAmount;

   public HealthBarRenderer() {
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   public void render(GuiGraphics graphics, float x, float y, float z, int h, int color, float opacity) {
      int a0 = Math.round(255.0F * opacity);
      int a1 = Math.round(100.0F * opacity);
      float time = MC.player.tickCount + ClientRenderHandler.renderTick;
      float damage = SHRenderHelper.interpolate(this.damageTaken, this.prevDamageTaken);
      float total = SHRenderHelper.interpolate(this.totalAmount, this.prevTotalAmount);
      int c2 = SHRenderHelper.getHalfShadowColor(color);
      int ch = h - 8;
      float cw = Mth.clamp((total - 3.0F) * -10.0F / 17.0F + 16.0F, 6.0F, 16.0F);
      float cs = Mth.clamp((total - 3.0F) * -4.0F / 17.0F + 6.0F, 2.0F, 6.0F);
      float cx = x - total * (cw + cs) / 2.0F + cs / 2.0F;
      float cy = y + 4.0F;
      float w = x - cx + 60.0F;
      // fundo em gradiente horizontal (aprox. por colunas)
      int x0 = (int)(x - w);
      int x1 = (int)(x + w);
      for (int px = x0; px < x1; px += 3) {
         float f = px < x ? (px - x0) / Math.max(1.0F, w) : 1.0F - (px - x) / Math.max(1.0F, w);
         float a = a1 * Math.max(0.0F, Math.min(1.0F, f));
         graphics.fill(px, (int)y, Math.min(px + 3, x1), (int)(y + h), argb(0, Math.round(a)));
      }

      for (int i = 0; i < this.healthTicks.size(); i++) {
         HealthBarRenderer.HealthTick tick = this.healthTicks.get(i);
         if (tick.isVisible()) {
            float off = Mth.sin(time / 2.0F + i * (float)Math.PI * 2.0F / total) * damage * ch;
            int ix = (int)cx;
            int iy = (int)(cy + off);
            int iw = (int)cw;
            if (tick.isFlashing()) {
               graphics.fill(ix, iy, ix + iw, iy + ch, argb(-1, a0));
            } else if (!tick.isArmor) {
               int c = tick.isFilled() ? color : c2;
               graphics.fillGradient(ix, iy, ix + iw, iy + ch, argb(c, tick.isFilled() ? a0 : a1), argb(c, tick.isFilled() ? a1 : a1 / 2));
            } else if (tick.isFilled()) {
               graphics.fill(ix, iy, ix + iw, iy + ch, argb(8684676, a0));
               float cx0 = cx;
               float cw0 = cw / 5.0F * 4.0F;
               graphics.fill((int)cx0, iy, (int)(cx0 + cw0), iy + ch, argb(12698049, a0));
               cx0 += cw0 / 4.0F;
               cw0 /= 2.0F;
               graphics.fill((int)cx0, iy, (int)(cx0 + cw0), iy + ch, argb(-1, a0));
            } else {
               graphics.fill(ix, iy, ix + iw, iy + ch, argb(5592405, a1));
            }

            cx += cw + cs;
         }
      }
   }

   public void render(float x, float y, float z, int h, int color, float opacity) {
      int a0 = Math.round(255.0F * opacity);
      int a1 = Math.round(100.0F * opacity);
      int padY = 4;
      float lean = 6.0F;
      float time = MC.player.tickCount + ClientRenderHandler.renderTick;
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      float damage = SHRenderHelper.interpolate(this.damageTaken, this.prevDamageTaken);
      float total = SHRenderHelper.interpolate(this.totalAmount, this.prevTotalAmount);
      int c2 = SHRenderHelper.getHalfShadowColor(color);
      int ch = h - 8;
      float cw = Mth.clamp((total - 3.0F) * -10.0F / 17.0F + 16.0F, 6.0F, 16.0F);
      float cs = Mth.clamp((total - 3.0F) * -4.0F / 17.0F + 6.0F, 2.0F, 6.0F);
      float cx = x - total * (cw + cs) / 2.0F + cs / 2.0F;
      float cy = y + 4.0F;
      float w = x - cx + 60.0F;
      buffer.addVertex(x - w, y + h, z).setColor(0, 0, 0, 0);
      buffer.addVertex(x, y + h, z).setColor(0, 0, 0, a1);
      buffer.addVertex(x, y, z).setColor(0, 0, 0, a1);
      buffer.addVertex(x - w, y, z).setColor(0, 0, 0, 0);
      buffer.addVertex(x, y + h, z).setColor(0, 0, 0, a1);
      buffer.addVertex(x + w, y + h, z).setColor(0, 0, 0, 0);
      buffer.addVertex(x + w, y, z).setColor(0, 0, 0, 0);
      buffer.addVertex(x, y, z).setColor(0, 0, 0, a1);

      for (int i = 0; i < this.healthTicks.size(); i++) {
         HealthBarRenderer.HealthTick tick = this.healthTicks.get(i);
         if (tick.isVisible()) {
            float off = Mth.sin(time / 2.0F + i * (float) Math.PI * 2.0F / total) * damage * ch;
            if (tick.isFlashing()) {
               buffer.addVertex(cx + cw - 6.0F, cy + ch + off, z).setColor(255, 255, 255, a0);
               buffer.addVertex(cx + cw + 6.0F, cy + off, z).setColor(255, 255, 255, a0);
               buffer.addVertex(cx + 6.0F, cy + off, z).setColor(255, 255, 255, a0);
               buffer.addVertex(cx - 6.0F, cy + ch + off, z).setColor(255, 255, 255, a0);
            } else if (!tick.isArmor) {
               int c = tick.isFilled() ? color : c2;
               int r = (c >> 16) & 255;
               int g = (c >> 8) & 255;
               int b = c & 255;
               buffer.addVertex(cx + cw - 6.0F, cy + ch + off, z).setColor(r, g, b, tick.isFilled() ? a1 : a1 / 2);
               buffer.addVertex(cx + cw + 6.0F, cy + off, z).setColor(r, g, b, tick.isFilled() ? a0 : a1);
               buffer.addVertex(cx + 6.0F, cy + off, z).setColor(r, g, b, tick.isFilled() ? a0 : a1);
               buffer.addVertex(cx - 6.0F, cy + ch + off, z).setColor(r, g, b, tick.isFilled() ? a1 : a1 / 2);
            } else if (tick.isFilled()) {
               buffer.addVertex(cx + cw - 6.0F, cy + ch + off, z).setColor(132, 132, 132, a0);
               buffer.addVertex(cx + cw + 6.0F, cy + off, z).setColor(132, 132, 132, a0);
               buffer.addVertex(cx + 6.0F, cy + off, z).setColor(132, 132, 132, a0);
               buffer.addVertex(cx - 6.0F, cy + ch + off, z).setColor(132, 132, 132, a0);
               float cx0 = cx;
               float cw0 = cw / 5.0F * 4.0F;
               buffer.addVertex(cx0 + cw0 - 6.0F, cy + ch + off, z).setColor(193, 193, 193, a0);
               buffer.addVertex(cx0 + cw0 + 6.0F, cy + off, z).setColor(193, 193, 193, a0);
               buffer.addVertex(cx0 + 6.0F, cy + off, z).setColor(193, 193, 193, a0);
               buffer.addVertex(cx0 - 6.0F, cy + ch + off, z).setColor(193, 193, 193, a0);
               cx0 += cw0 / 4.0F;
               cw0 /= 2.0F;
               buffer.addVertex(cx0 + cw0 - 6.0F, cy + ch + off, z).setColor(a0, a0, a0, a0);
               buffer.addVertex(cx0 + cw0 + 6.0F, cy + off, z).setColor(a0, a0, a0, a0);
               buffer.addVertex(cx0 + 6.0F, cy + off, z).setColor(a0, a0, a0, a0);
               buffer.addVertex(cx0 - 6.0F, cy + ch + off, z).setColor(a0, a0, a0, a0);
            } else {
               buffer.addVertex(cx + cw - 6.0F, cy + ch + off, z).setColor(85, 85, 85, a1 / 2);
               buffer.addVertex(cx + cw + 6.0F, cy + off, z).setColor(85, 85, 85, a1);
               buffer.addVertex(cx + 6.0F, cy + off, z).setColor(85, 85, 85, a1);
               buffer.addVertex(cx - 6.0F, cy + ch + off, z).setColor(85, 85, 85, a1 / 2);
            }

            cx += cw + cs;
         }
      }

      BufferUploader.drawWithShader(buffer.build());
   }

   public void update(FiskTagHealthProvider data) {
      int prevHealth = this.health;
      int prevMaxHealth = this.maxHealth;
      int prevArmor = this.armor;
      int prevMaxArmor = this.maxArmor;
      this.prevDamageTaken = this.damageTaken;
      this.prevTotalAmount = this.totalAmount;
      this.health = data.getHealth();
      this.maxHealth = data.getMaxHealth();
      this.armor = data.getArmor();
      this.maxArmor = data.getMaxArmor();
      if (this.maxArmor < 0) {
         this.maxHealth = Math.max(this.maxHealth + this.maxArmor, 0);
         this.maxArmor = 0;
         this.armor = 0;
      }

      if (this.totalLostTime > 0 && --this.totalLostTime == 0) {
         this.healthLost = 0;
         this.armorLost = 0;
      }

      this.damageTaken *= 0.4F;
      if ((this.health != prevHealth || this.armor != prevArmor) && !this.healthTicks.isEmpty()) {
         this.damageTaken = this.damageTaken + (float)(Math.abs(prevHealth - this.health) + Math.abs(prevArmor - this.armor)) / this.healthTicks.size();
         this.healthLost = Math.max(this.healthLost + prevHealth - this.health, 0);
         this.armorLost = Math.max(this.armorLost + prevArmor - this.armor, 0);
      }

      if (this.health < prevHealth || this.armor < prevArmor) {
         this.totalLostTime = 8;
         this.damageTaken *= 2.0F;
      }

      for (int i = prevMaxHealth; i < this.maxHealth; i++) {
         this.healthTicks.add(i, new HealthBarRenderer.HealthTick(false));
      }

      for (int i = prevMaxArmor; i < this.maxArmor; i++) {
         this.healthTicks.add(this.maxHealth + i, new HealthBarRenderer.HealthTick(true));
      }

      this.healthAmount = this.healthAmount + (this.maxHealth - this.healthAmount) / 4.0F;
      this.armorAmount = this.armorAmount + (this.maxArmor - this.armorAmount) / 4.0F;
      this.totalAmount = this.healthAmount + this.armorAmount;
      int nextArmor = -1;
      int nextHealth = -1;

      for (int i = 0; i < this.healthTicks.size(); i++) {
         HealthBarRenderer.HealthTick tick = this.healthTicks.get(i);
         tick.index = tick.isArmor ? ++nextArmor : ++nextHealth;
         if (!tick.isVisible() && tick.index >= (tick.isArmor ? this.maxArmor : this.maxHealth)) {
            this.healthTicks.remove(i);
            i--;
         }
      }
   }

   private class HealthTick {
      private final boolean isArmor;
      private int index;
      private boolean filled;
      private boolean flashing;

      public HealthTick(boolean isArmor) {
         this.isArmor = isArmor;
      }

      public boolean isFilled() {
         return this.index >= (this.isArmor ? HealthBarRenderer.this.maxArmor : HealthBarRenderer.this.maxHealth)
            ? this.filled
            : (this.filled = this.index < (this.isArmor ? HealthBarRenderer.this.armor : HealthBarRenderer.this.health));
      }

      public boolean isFlashing() {
         return this.index >= (this.isArmor ? HealthBarRenderer.this.maxArmor : HealthBarRenderer.this.maxHealth)
            ? this.flashing
            : (
               this.flashing = this.isArmor
                  ? this.index >= HealthBarRenderer.this.armor && this.index < HealthBarRenderer.this.armor + HealthBarRenderer.this.armorLost
                  : this.index >= HealthBarRenderer.this.health && this.index < HealthBarRenderer.this.health + HealthBarRenderer.this.healthLost
            );
      }

      public boolean isVisible() {
         return this.isArmor ? this.index < Math.round(HealthBarRenderer.this.armorAmount) : this.index < Math.round(HealthBarRenderer.this.healthAmount);
      }
   }
}
