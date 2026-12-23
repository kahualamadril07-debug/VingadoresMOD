package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementTreadmill extends HudElement {
   private KeyBinding nextKey;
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
      if (type == ElementType.BOSSHEALTH && SpeedsterHelper.isOnTreadmill(this.mc.field_71439_g)) {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
         this.mc.func_110434_K().func_110577_a(ICONS);
         int x = width / 2;
         int y = 10;
         int cap = DataManager.speedXpBarCap(this.mc.field_71439_g);
         int left = x - 91;
         if (cap > 0) {
            short barWidth = 182;
            int filled = (int)(Vars.SPEED_EXPERIENCE_BAR.get(this.mc.field_71439_g) * (barWidth + 1));
            this.func_73729_b(left, y, 0, 9, barWidth, 5);
            if (filled > 0) {
               this.func_73729_b(left, y, 0, 14, filled, 5);
            }
         }

         if (Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.field_71439_g) > 0) {
            String s = Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.field_71439_g) + "";
            int x1 = x - (this.mc.field_71466_p.func_78256_a(s) + 8) / 2;
            int y1 = y - 1;
            this.mc.field_71466_p.func_78276_b(s, x1 + 1, y1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1 - 1, y1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1 + 1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1 - 1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1, 16566021);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.func_110434_K().func_110577_a(ICONS);
            this.func_73729_b(
               x - 5 + (this.mc.field_71466_p.func_78256_a(s) - 8) / 2,
               y - 6,
               0 + Modifier.SUPER_SPEED.getIcon().x * 18,
               29 + Modifier.SUPER_SPEED.getIcon().y * 18,
               18,
               18
            );
         }

         left = x - 45;
         this.mc.func_110434_K().func_110577_a(ICONS);
         this.func_73729_b(left, y + 12, 0, 19, 91, 5);
         this.func_73729_b(left, y + 12, 0, 24, (int)(SHRenderHelper.interpolate(this.timer, this.prevTimer) * 91.0F), 5);
         if (this.nextKey != null) {
            String s = GameSettings.func_74298_c(this.nextKey.func_151463_i());
            int x1 = x - 48 - this.mc.field_71466_p.func_78256_a(s);
            int y1 = y + 11;
            this.mc.field_71466_p.func_78276_b(s, x1 + 1, y1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1 - 1, y1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1 + 1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1 - 1, 0);
            this.mc.field_71466_p.func_78276_b(s, x1, y1, -1);
         }

         String s = I18n.func_135052_a(
            "gui.treadmill.streak",
            new Object[]{this.successCount, 2 + (int)(2.0F * MathHelper.func_76129_c(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.field_71439_g).byteValue()))}
         );
         int x1 = x + 50;
         int y1 = y + 11;
         this.mc.field_71466_p.func_78276_b(s, x1 + 1, y1, 0);
         this.mc.field_71466_p.func_78276_b(s, x1 - 1, y1, 0);
         this.mc.field_71466_p.func_78276_b(s, x1, y1 + 1, 0);
         this.mc.field_71466_p.func_78276_b(s, x1, y1 - 1, 0);
         this.mc.field_71466_p.func_78276_b(s, x1, y1, -1);
         GL11.glDisable(3042);
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         this.prevTimer = this.timer;
         if (this.nextKey == null) {
            this.nextKey = this.mc.field_71474_y.field_74370_x;
         }

         if (SpeedsterHelper.isOnTreadmill(this.mc.field_71439_g)) {
            float increment = 0.15F * (1.0F + Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.field_71439_g).byteValue() / 20.0F);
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

            this.timer = MathHelper.func_76131_a(this.timer, 0.0F, 1.0F);
            if (this.timer == 0.0F) {
               this.success = false;
            }

            if (!this.increase && this.timer < 0.66F && prevTimer >= 0.66F && !this.success) {
               this.successCount = 0;
               this.nextKey = this.mc.field_71474_y.field_74370_x;
            }

            boolean flag = this.successCount == 0;
            if (this.timer == 0.0F
               && this.successCount >= 2 + (int)(2.0F * MathHelper.func_76129_c(Vars.SPEED_EXPERIENCE_LEVEL.get(this.mc.field_71439_g).byteValue()))) {
               this.successCount = 0;
               DataManager.addSpeedExperience(this.mc.field_71439_g, 1);
            }

            if (this.timer == 0.0F && flag && !Vars.TREADMILL_DECREASING.get(this.mc.field_71439_g)) {
               Vars.TREADMILL_DECREASING.set(this.mc.field_71439_g, flag).sync();
            }
         }
      }
   }

   @Override
   public void keyPress() {
      if (SpeedsterHelper.isOnTreadmill(this.mc.field_71439_g)) {
         if (this.mc.field_71474_y.field_74370_x.func_151470_d()) {
            if (!this.keyLeftPressed) {
               this.keyLeftPressed = true;
               this.keyPress(this.mc.field_71474_y.field_74370_x);
            }
         } else {
            this.keyLeftPressed = false;
         }

         if (this.mc.field_71474_y.field_74366_z.func_151470_d()) {
            if (!this.keyRightPressed) {
               this.keyRightPressed = true;
               this.keyPress(this.mc.field_71474_y.field_74366_z);
            }
         } else {
            this.keyRightPressed = false;
         }
      }
   }

   private void keyPress(KeyBinding key) {
      if (key == this.nextKey && this.timer >= 0.66F && !this.success) {
         this.successCount++;
         this.nextKey = key == this.mc.field_71474_y.field_74370_x ? this.mc.field_71474_y.field_74366_z : this.mc.field_71474_y.field_74370_x;
         this.success = true;
         Vars.TREADMILL_DECREASING.set(this.mc.field_71439_g, false).sync();
      } else {
         this.successCount = 0;
         this.nextKey = this.mc.field_71474_y.field_74370_x;
      }
   }
}
