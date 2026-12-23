package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.Options;
import net.minecraft.client.KeyMapping;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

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
      if (type == ElementType.BOSSHEALTH && SpeedsterHelper.isOnTreadmill(this.mc.thePlayer)) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
         this.mc.getTextureManager().bindTexture(ICONS);
         int x = width / 2;
         int y = 10;
         int cap = DataManager.speedXpBarCap(this.mc.thePlayer);
         int left = x - 91;
         if (cap > 0) {
            short barWidth = 182;
            int filled = (int)(Vars.SPEED_EXPERIENCE_BAR.get(this.mc.thePlayer) * (barWidth + 1));
            this.drawTexturedModalRect(left, y, 0, 9, barWidth, 5);
            if (filled > 0) {
               this.drawTexturedModalRect(left, y, 0, 14, filled, 5);
            }
         }

         if (Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.thePlayer) > 0) {
            String s = Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.thePlayer) + "";
            int x1 = x - (this.mc.fontRendererObj.getStringWidth(s) + 8) / 2;
            int y1 = y - 1;
            this.mc.fontRendererObj.drawString(s, x1 + 1, y1, 0);
            this.mc.fontRendererObj.drawString(s, x1 - 1, y1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1 + 1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1 - 1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1, 16566021);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(ICONS);
            this.drawTexturedModalRect(
               x - 5 + (this.mc.fontRendererObj.getStringWidth(s) - 8) / 2,
               y - 6,
               0 + Modifier.SUPER_SPEED.getIcon().x * 18,
               29 + Modifier.SUPER_SPEED.getIcon().y * 18,
               18,
               18
            );
         }

         left = x - 45;
         this.mc.getTextureManager().bindTexture(ICONS);
         this.drawTexturedModalRect(left, y + 12, 0, 19, 91, 5);
         this.drawTexturedModalRect(left, y + 12, 0, 24, (int)(SHRenderHelper.interpolate(this.timer, this.prevTimer) * 91.0F), 5);
         if (this.nextKey != null) {
            String s = GameSettings.getKeyDisplayString(this.nextKey.getKeyCode());
            int x1 = x - 48 - this.mc.fontRendererObj.getStringWidth(s);
            int y1 = y + 11;
            this.mc.fontRendererObj.drawString(s, x1 + 1, y1, 0);
            this.mc.fontRendererObj.drawString(s, x1 - 1, y1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1 + 1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1 - 1, 0);
            this.mc.fontRendererObj.drawString(s, x1, y1, -1);
         }

         String s = I18n.format(
            "gui.treadmill.streak",
            new Object[]{this.successCount, 2 + (int)(2.0F * Mth.sqrt_float(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.thePlayer).byteValue()))}
         );
         int x1 = x + 50;
         int y1 = y + 11;
         this.mc.fontRendererObj.drawString(s, x1 + 1, y1, 0);
         this.mc.fontRendererObj.drawString(s, x1 - 1, y1, 0);
         this.mc.fontRendererObj.drawString(s, x1, y1 + 1, 0);
         this.mc.fontRendererObj.drawString(s, x1, y1 - 1, 0);
         this.mc.fontRendererObj.drawString(s, x1, y1, -1);
         GL11.glDisable(3042);
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         this.prevTimer = this.timer;
         if (this.nextKey == null) {
            this.nextKey = this.mc.gameSettings.keyBindLeft;
         }

         if (SpeedsterHelper.isOnTreadmill(this.mc.thePlayer)) {
            float increment = 0.15F * (1.0F + Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.thePlayer).byteValue() / 20.0F);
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

            this.timer = Mth.clamp_float(this.timer, 0.0F, 1.0F);
            if (this.timer == 0.0F) {
               this.success = false;
            }

            if (!this.increase && this.timer < 0.66F && prevTimer >= 0.66F && !this.success) {
               this.successCount = 0;
               this.nextKey = this.mc.gameSettings.keyBindLeft;
            }

            boolean flag = this.successCount == 0;
            if (this.timer == 0.0F
               && this.successCount >= 2 + (int)(2.0F * Mth.sqrt_float(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.thePlayer).byteValue()))) {
               this.successCount = 0;
               DataManager.addSpeedExperience(this.mc.thePlayer, 1);
            }

            if (this.timer == 0.0F && flag && !Vars.TREADMILL_DECREASING.get(this.mc.thePlayer)) {
               Vars.TREADMILL_DECREASING.set(this.mc.thePlayer, flag).sync();
            }
         }
      }
   }

   @Override
   public void keyPress() {
      if (SpeedsterHelper.isOnTreadmill(this.mc.thePlayer)) {
         if (this.mc.gameSettings.keyBindLeft.getIsKeyPressed()) {
            if (!this.keyLeftPressed) {
               this.keyLeftPressed = true;
               this.keyPress(this.mc.gameSettings.keyBindLeft);
            }
         } else {
            this.keyLeftPressed = false;
         }

         if (this.mc.gameSettings.keyBindRight.getIsKeyPressed()) {
            if (!this.keyRightPressed) {
               this.keyRightPressed = true;
               this.keyPress(this.mc.gameSettings.keyBindRight);
            }
         } else {
            this.keyRightPressed = false;
         }
      }
   }

   private void keyPress(KeyMapping key) {
      if (key == this.nextKey && this.timer >= 0.66F && !this.success) {
         this.successCount++;
         this.nextKey = key == this.mc.gameSettings.keyBindLeft ? this.mc.gameSettings.keyBindRight : this.mc.gameSettings.keyBindLeft;
         this.success = true;
         Vars.TREADMILL_DECREASING.set(this.mc.thePlayer, false).sync();
      } else {
         this.successCount = 0;
         this.nextKey = this.mc.gameSettings.keyBindLeft;
      }
   }
}
