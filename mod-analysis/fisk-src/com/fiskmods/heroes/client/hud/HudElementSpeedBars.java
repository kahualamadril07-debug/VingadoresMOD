package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementSpeedBars extends HudElement {
   public HudElementSpeedBars(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && Vars.SPEEDING.get(this.mc.field_71439_g)) {
         HeroIteration iter = HeroTracker.iter(this.mc.field_71439_g);
         if (iter != null && iter.hero.getModifiers().contains(Modifier.SUPER_SPEED) && Vars.SPEED.get(this.mc.field_71439_g) > 0) {
            List<SpeedsterHelper.SpeedBar> list = SpeedsterHelper.getSpeedSettingList(this.mc.field_71439_g);
            Map<SpeedsterHelper.SpeedBar, Integer> map = new LinkedHashMap<>();

            for (SpeedsterHelper.SpeedBar bar : SpeedsterHelper.SpeedBar.values()) {
               map.put(bar, SpeedsterHelper.getMaxSpeedSetting(this.mc.field_71439_g, bar));
            }

            int cap = 10;
            int rows = 0;
            int index = 0;
            int column = 0;
            int y1 = HudElementPowerIcons.yPos;
            int x1 = HudElementPowerIcons.xPos + (SHClientConfig.hudAlign.left ? 2 : -2);
            int maxWidth = 0;

            for (Entry<SpeedsterHelper.SpeedBar, Integer> e : map.entrySet()) {
               int bars = e.getValue();
               if (bars > 0) {
                  maxWidth = Math.max(maxWidth, 3 + Math.min(bars, cap - 1) * 4);
                  rows += Math.max(bars / cap, 1);
               }
            }

            for (Entry<SpeedsterHelper.SpeedBar, Integer> e : map.entrySet()) {
               int bars = e.getValue();
               if (bars > 0) {
                  for (int i = 1; i <= bars; i++) {
                     if (column == 0) {
                        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                        this.drawBox(x1, HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : (rows + 1) * 4), 3 + Math.min(bars - i, cap - 1) * 4);
                     }

                     this.drawBar(
                        x1 - (SHClientConfig.hudAlign.left ? -column * 4 - 1 : (column + 1) * 4),
                        HudElementPowerIcons.yPos + 1 - (SHClientConfig.hudAlign.top ? 0 : (rows + 1) * 4),
                        e.getKey().getColor(this.mc.field_71439_g),
                        index < Vars.SPEED.get(this.mc.field_71439_g)
                     );
                     index++;
                     if (++column >= cap && i < bars) {
                        HudElementPowerIcons.yPos += 4;
                        column = 0;
                     }
                  }

                  HudElementPowerIcons.yPos += 4;
                  column = 0;
               }
            }

            String s = String.valueOf(Vars.SPEED.get(this.mc.field_71439_g));
            this.func_73731_b(
               this.mc.field_71466_p,
               s,
               HudElementPowerIcons.xPos - (SHClientConfig.hudAlign.left ? -maxWidth - 8 : maxWidth + 8 + this.mc.field_71466_p.func_78256_a(s)),
               !SHClientConfig.hudAlign.top
                  ? Math.min(y1 - (rows + 1) * 2, y1 + 4) - this.mc.field_71466_p.field_78288_b / 2
                  : Math.max(y1 - this.mc.field_71466_p.field_78288_b / 2 + (rows + 1) * 2, y1) - 1,
               -1
            );
            if (rows == 1) {
               HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 4 : -4);
            }

            HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 8 : y1 - HudElementPowerIcons.yPos - (rows + 1) * 4 - 8);
         }

         HudElementPowerIcons.yPos = HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : this.mc.field_71466_p.field_78288_b);
         int kmph = (int)Math.round(DataManager.getVelocity(this.mc.field_71439_g));
         float multiplier = kmph / SpeedsterHelper.getPlayerTopSpeed(this.mc.field_71439_g);
         int barWidth = Math.min((int)(100.0F * multiplier), 100);
         String s = SHClientConfig.useMiles ? Math.round(kmph * 0.6213712F) + " mph" : kmph + " km/h";
         this.func_73731_b(
            this.mc.field_71466_p, s, SHClientConfig.hudAlign.left ? 4 : width - 4 - this.mc.field_71466_p.func_78256_a(s), HudElementPowerIcons.yPos, -1
         );
         HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? this.mc.field_71466_p.field_78288_b + 3 : -3);
         Vec3 color = SpeedsterHelper.getTrailLightning(this.mc.field_71439_g).getVecColor(this.mc.field_71439_g);
         float shadeFactor = 0.25F;
         GL11.glDisable(3553);
         SHRenderHelper.setGlColor(Vectors.multiply(color, shadeFactor));
         this.func_73729_b(
            SHClientConfig.hudAlign.left ? 4 : width - 4 - barWidth + 1,
            HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 3) + 1,
            0,
            0,
            barWidth,
            2
         );
         SHRenderHelper.setGlColor(color);
         this.func_73729_b(
            SHClientConfig.hudAlign.left ? 4 : width - 4 - barWidth, HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 3), 0, 0, barWidth, 2
         );
         GL11.glEnable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 8 : -8);
         return true;
      } else {
         return true;
      }
   }

   public void drawBox(int x, int y, int width) {
      int u = 89;
      int v = 252;
      int height = 4;
      if (!SHClientConfig.hudAlign.left) {
         x -= width + 2;
      }

      this.func_73729_b(x, y, 88, 252, 1, 4);
      this.func_73729_b(x + width + 1, y, 90, 252, 1, 4);
      float f = 0.00390625F;
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x + 1, y + height, this.field_73735_i, u * f, (v + height) * f);
      tessellator.func_78374_a(x + 1 + width, y + height, this.field_73735_i, u * f, (v + height) * f);
      tessellator.func_78374_a(x + 1 + width, y, this.field_73735_i, u * f, v * f);
      tessellator.func_78374_a(x + 1, y, this.field_73735_i, u * f, v * f);
      tessellator.func_78381_a();
   }

   public void drawBar(int x, int y, Vec3 color, boolean filled) {
      float contrast = filled ? 0.3F : 0.4F;
      float lightness = filled ? 1.0F : 0.25F;
      GL11.glColor4d(
         (color.field_72450_a + contrast) * lightness, (color.field_72448_b + contrast) * lightness, (color.field_72449_c + contrast) * lightness, 1.0
      );
      this.func_73729_b(x, y, 91, 254, 3, 2);
      GL11.glColor4d(color.field_72450_a * lightness, color.field_72448_b * lightness, color.field_72449_c * lightness, 1.0);
      this.func_73729_b(x, y, 94, 254, 3, 2);
      GL11.glColor4d(
         (color.field_72450_a - contrast) * lightness, (color.field_72448_b - contrast) * lightness, (color.field_72449_c - contrast) * lightness, 1.0
      );
      this.func_73729_b(x, y, 97, 254, 3, 2);
   }
}
