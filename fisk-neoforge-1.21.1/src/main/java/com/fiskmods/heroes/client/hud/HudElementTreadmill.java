package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementTreadmill (1.7.10): minijogo da esteira (XP de velocidade,
 * temporizador e sequencia A/D). Adaptacao 1.21.1: nomes de tecla via InputConstants.
 */
public class HudElementTreadmill extends HudElement {
   private KeyMapping nextKey;
   private boolean keyLeftPressed = false;
   private boolean keyRightPressed = false;
   public float timer;
   public float prevTimer;
   public int successCount;
   private boolean increase;
   private boolean success;

   public HudElementTreadmill(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.BOSSHEALTH && SpeedsterHelper.isOnTreadmill(this.mc.player)) {
         this.resetColor();
         this.bindTexture(ICONS);
         int x = width / 2;
         int y = 10;
         int cap = DataManager.speedXpBarCap(this.mc.player);
         int left = x - 91;
         if (cap > 0) {
            short barWidth = 182;
            int filled = (int)(Vars.SPEED_EXPERIENCE_BAR.get(this.mc.player) * (barWidth + 1));
            this.blit(left, y, 0, 9, barWidth, 5);
            if (filled > 0) {
               this.blit(left, y, 0, 14, filled, 5);
            }
         }

         if (Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.player) > 0) {
            String s = Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.player) + "";
            int x1 = x - (this.stringWidth(s) + 8) / 2;
            int y1 = y - 1;
            this.drawString(s, x1 + 1, y1, 0);
            this.drawString(s, x1 - 1, y1, 0);
            this.drawString(s, x1, y1 + 1, 0);
            this.drawString(s, x1, y1 - 1, 0);
            this.drawString(s, x1, y1, 16566021);
            this.resetColor();
            this.bindTexture(ICONS);
            this.blit(
               x - 5 + (this.stringWidth(s) - 8) / 2,
               y - 6,
               0 + Modifier.SUPER_SPEED.getIcon().x * 18,
               29 + Modifier.SUPER_SPEED.getIcon().y * 18,
               18,
               18
            );
         }

         left = x - 45;
         this.bindTexture(ICONS);
         this.blit(left, y + 12, 0, 19, 91, 5);
         this.blit(left, y + 12, 0, 24, (int)(SHRenderHelper.interpolate(this.timer, this.prevTimer) * 91.0F), 5);
         if (this.nextKey != null) {
            String s = HudElementKeybinds.getButtonName(HudElementKeybinds.keyCodeOf(this.nextKey));
            int x1 = x - 48 - this.stringWidth(s);
            int y1 = y + 11;
            this.drawString(s, x1 + 1, y1, 0);
            this.drawString(s, x1 - 1, y1, 0);
            this.drawString(s, x1, y1 + 1, 0);
            this.drawString(s, x1, y1 - 1, 0);
            this.drawString(s, x1, y1, -1);
         }

         String s = I18n.get(
            "gui.treadmill.streak",
            this.successCount, 2 + (int)(2.0F * Mth.ceil(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.player).byteValue()))
         );
         int x1 = x + 50;
         int y1 = y + 11;
         this.drawString(s, x1 + 1, y1, 0);
         this.drawString(s, x1 - 1, y1, 0);
         this.drawString(s, x1, y1 + 1, 0);
         this.drawString(s, x1, y1 - 1, 0);
         this.drawString(s, x1, y1, -1);
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         this.prevTimer = this.timer;
         if (this.nextKey == null) {
            this.nextKey = this.mc.options.keyLeft;
         }

         if (SpeedsterHelper.isOnTreadmill(this.mc.player)) {
            float increment = 0.15F * (1.0F + Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.player).byteValue() / 20.0F);
            float prevTimer = this.timer;
            if (this.increase) {
               if (this.timer < 1.0F) {
                  this.timer += increment;
               }
            } else if (this.timer > 0.0F) {
               this.timer -= increment;
            }

            if (this.timer >= 1.0F) {
               this.increase = false;
            } else if (this.timer <= 0.0F) {
               this.increase = true;
            }

            this.timer = Mth.clamp(this.timer, 0.0F, 1.0F);
            if (this.timer == 0.0F) {
               this.success = false;
            }

            if (!this.increase && this.timer < 0.66F && prevTimer >= 0.66F && !this.success) {
               this.successCount = 0;
               this.nextKey = this.mc.options.keyLeft;
            }

            boolean flag = this.successCount == 0;
            if (this.timer == 0.0F
               && this.successCount >= 2 + (int)(2.0F * Mth.ceil(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.player).byteValue()))) {
               this.successCount = 0;
               DataManager.addSpeedExperience(this.mc.player, 1);
            }

            if (this.timer == 0.0F && flag && !Vars.TREADMILL_DECREASING.get(this.mc.player)) {
               Vars.TREADMILL_DECREASING.set(this.mc.player, flag).sync();
            }
         }
      }
   }

   @Override
   public void keyPress() {
      if (SpeedsterHelper.isOnTreadmill(this.mc.player)) {
         if (this.mc.options.keyLeft.isDown()) {
            if (!this.keyLeftPressed) {
               this.keyLeftPressed = true;
               this.keyPress(this.mc.options.keyLeft);
            }
         } else {
            this.keyLeftPressed = false;
         }

         if (this.mc.options.keyRight.isDown()) {
            if (!this.keyRightPressed) {
               this.keyRightPressed = true;
               this.keyPress(this.mc.options.keyRight);
            }
         } else {
            this.keyRightPressed = false;
         }
      }
   }

   private void keyPress(KeyMapping key) {
      if (key == this.nextKey && this.timer >= 0.66F && !this.success) {
         this.successCount++;
         this.nextKey = key == this.mc.options.keyLeft ? this.mc.options.keyRight : this.mc.options.keyLeft;
         this.success = true;
         Vars.TREADMILL_DECREASING.set(this.mc.player, false).sync();
      } else {
         this.successCount = 0;
         this.nextKey = this.mc.options.keyLeft;
      }
   }
}
