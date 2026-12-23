package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FiskTagHealthProvider;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public class HealthBarRenderer {
   private static final Minecraft MC = Minecraft.getMinecraft();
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

   public void render(float x, float y, float z, int h, int color, float opacity) {
      int a0 = Math.round(255.0F * opacity);
      int a1 = Math.round(100.0F * opacity);
      int padY = 4;
      float lean = 6.0F;
      float time = MC.thePlayer.ticksExisted + ClientRenderHandler.renderTick;
      Tessellator tessellator = Tessellator.instance;
      float damage = SHRenderHelper.interpolate(this.damageTaken, this.prevDamageTaken);
      float total = SHRenderHelper.interpolate(this.totalAmount, this.prevTotalAmount);
      int c2 = SHRenderHelper.getHalfShadowColor(color);
      int ch = h - 8;
      float cw = Mth.clamp_float((total - 3.0F) * -10.0F / 17.0F + 16.0F, 6.0F, 16.0F);
      float cs = Mth.clamp_float((total - 3.0F) * -4.0F / 17.0F + 6.0F, 2.0F, 6.0F);
      float cx = x - total * (cw + cs) / 2.0F + cs / 2.0F;
      float cy = y + 4.0F;
      float w = x - cx + 60.0F;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y + h, z);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, z);
      tessellator.addVertex(x, y, z);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x - w, y, z);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y + h, z);
      tessellator.setColorRGBA(0, 0, 0, 0);
      tessellator.addVertex(x + w, y + h, z);
      tessellator.addVertex(x + w, y, z);
      tessellator.setColorRGBA(0, 0, 0, a1);
      tessellator.addVertex(x, y, z);

      for (int i = 0; i < this.healthTicks.size(); i++) {
         HealthBarRenderer.HealthTick tick = this.healthTicks.get(i);
         if (tick.isVisible()) {
            float off = Mth.sin(time / 2.0F + i * (float) Math.PI * 2.0F / total) * damage * ch;
            if (tick.isFlashing()) {
               tessellator.setColorRGBA_I(-1, a0);
               tessellator.addVertex(cx + cw - 6.0F, cy + ch + off, z);
               tessellator.addVertex(cx + cw + 6.0F, cy + off, z);
               tessellator.addVertex(cx + 6.0F, cy + off, z);
               tessellator.addVertex(cx - 6.0F, cy + ch + off, z);
            } else if (!tick.isArmor) {
               int c = tick.isFilled() ? color : c2;
               tessellator.setColorRGBA_I(c, tick.isFilled() ? a1 : a1 / 2);
               tessellator.addVertex(cx + cw - 6.0F, cy + ch + off, z);
               tessellator.setColorRGBA_I(c, tick.isFilled() ? a0 : a1);
               tessellator.addVertex(cx + cw + 6.0F, cy + off, z);
               tessellator.addVertex(cx + 6.0F, cy + off, z);
               tessellator.setColorRGBA_I(c, tick.isFilled() ? a1 : a1 / 2);
               tessellator.addVertex(cx - 6.0F, cy + ch + off, z);
            } else if (tick.isFilled()) {
               tessellator.setColorRGBA_I(8684676, a0);
               tessellator.addVertex(cx + cw - 6.0F, cy + ch + off, z);
               tessellator.addVertex(cx + cw + 6.0F, cy + off, z);
               tessellator.addVertex(cx + 6.0F, cy + off, z);
               tessellator.addVertex(cx - 6.0F, cy + ch + off, z);
               float cx0 = cx;
               float cw0 = cw / 5.0F * 4.0F;
               tessellator.setColorRGBA_I(12698049, a0);
               tessellator.addVertex(cx0 + cw0 - 6.0F, cy + ch + off, z);
               tessellator.addVertex(cx0 + cw0 + 6.0F, cy + off, z);
               tessellator.addVertex(cx0 + 6.0F, cy + off, z);
               tessellator.addVertex(cx0 - 6.0F, cy + ch + off, z);
               cx0 += cw0 / 4.0F;
               cw0 /= 2.0F;
               tessellator.setColorRGBA(a0, a0, a0, a0);
               tessellator.addVertex(cx0 + cw0 - 6.0F, cy + ch + off, z);
               tessellator.addVertex(cx0 + cw0 + 6.0F, cy + off, z);
               tessellator.addVertex(cx0 + 6.0F, cy + off, z);
               tessellator.addVertex(cx0 - 6.0F, cy + ch + off, z);
            } else {
               tessellator.setColorRGBA_I(5592405, a1 / 2);
               tessellator.addVertex(cx + cw - 6.0F, cy + ch + off, z);
               tessellator.setColorRGBA_I(5592405, a1);
               tessellator.addVertex(cx + cw + 6.0F, cy + off, z);
               tessellator.addVertex(cx + 6.0F, cy + off, z);
               tessellator.setColorRGBA_I(5592405, a1 / 2);
               tessellator.addVertex(cx - 6.0F, cy + ch + off, z);
            }

            cx += cw + cs;
         }
      }

      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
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
