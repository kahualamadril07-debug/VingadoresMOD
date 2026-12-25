package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de HudElementSpeedBars (1.7.10): barras de nivel de velocidade + leitura km/h.
 * Consome/muta o cursor estatico HudElementPowerIcons.yPos, como no original.
 */
public class HudElementSpeedBars extends HudElement {
   public HudElementSpeedBars(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && Vars.SPEEDING.get(this.mc.player)) {
         HeroIteration iter = HeroTracker.iter(this.mc.player);
         if (iter != null && iter.hero.getModifiers().contains(Modifier.SUPER_SPEED) && Vars.SPEED.get(this.mc.player) > 0) {
            List<SpeedsterHelper.SpeedBar> list = SpeedsterHelper.getSpeedSettingList(this.mc.player);
            Map<SpeedsterHelper.SpeedBar, Integer> map = new LinkedHashMap<>();

            for (SpeedsterHelper.SpeedBar bar : SpeedsterHelper.SpeedBar.values()) {
               map.put(bar, SpeedsterHelper.getMaxSpeedSetting(this.mc.player, bar));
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
                        this.glColor(1.0F, 1.0F, 1.0F, 1.0F);
                        this.drawBox(x1, HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : (rows + 1) * 4), 3 + Math.min(bars - i, cap - 1) * 4);
                     }

                     this.drawBar(
                        x1 - (SHClientConfig.hudAlign.left ? -column * 4 - 1 : (column + 1) * 4),
                        HudElementPowerIcons.yPos + 1 - (SHClientConfig.hudAlign.top ? 0 : (rows + 1) * 4),
                        e.getKey().getColor(this.mc.player),
                        index < Vars.SPEED.get(this.mc.player)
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

            String s = String.valueOf(Vars.SPEED.get(this.mc.player));
            this.drawString(
               s,
               HudElementPowerIcons.xPos - (SHClientConfig.hudAlign.left ? -maxWidth - 8 : maxWidth + 8 + this.stringWidth(s)),
               !SHClientConfig.hudAlign.top
                  ? Math.min(y1 - (rows + 1) * 2, y1 + 4) - this.fontHeight() / 2
                  : Math.max(y1 - this.fontHeight() / 2 + (rows + 1) * 2, y1) - 1,
               -1
            );
            if (rows == 1) {
               HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 4 : -4);
            }

            HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 8 : y1 - HudElementPowerIcons.yPos - (rows + 1) * 4 - 8);
         }

         HudElementPowerIcons.yPos = HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : this.fontHeight());
         int kmph = (int)Math.round(DataManager.getVelocity(this.mc.player));
         float multiplier = kmph / SpeedsterHelper.getPlayerTopSpeed(this.mc.player);
         int barWidth = Math.min((int)(100.0F * multiplier), 100);
         String s = SHClientConfig.useMiles ? Math.round(kmph * 0.6213712F) + " mph" : kmph + " km/h";
         this.drawString(s, SHClientConfig.hudAlign.left ? 4 : width - 4 - this.stringWidth(s), HudElementPowerIcons.yPos, -1);
         HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? this.fontHeight() + 3 : -3);
         Vec3 color = SpeedsterHelper.getTrailLightning(this.mc.player).getVecColor(this.mc.player);
         float shadeFactor = 0.25F;
         Vec3 shaded = Vectors.multiply(color, shadeFactor);
         this.glColor((float)shaded.x, (float)shaded.y, (float)shaded.z, 1.0F);
         this.fillRect(
            SHClientConfig.hudAlign.left ? 4 : width - 4 - barWidth + 1,
            HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 3) + 1,
            barWidth,
            2
         );
         this.glColor((float)color.x, (float)color.y, (float)color.z, 1.0F);
         this.fillRect(SHClientConfig.hudAlign.left ? 4 : width - 4 - barWidth, HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 3), barWidth, 2);
         this.resetColor();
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

      this.bindTexture(ICONS);
      this.blit(x, y, 88, 252, 1, 4);
      this.blit(x + width + 1, y, 90, 252, 1, 4);
      this.blitScaled(ICONS, x + 1, y, width, height, u, v, 1, height, 256, 256);
   }

   public void drawBar(int x, int y, Vec3 color, boolean filled) {
      float contrast = filled ? 0.3F : 0.4F;
      float lightness = filled ? 1.0F : 0.25F;
      this.bindTexture(ICONS);
      this.glColor((float)((color.x + contrast) * lightness), (float)((color.y + contrast) * lightness), (float)((color.z + contrast) * lightness), 1.0F);
      this.blit(x, y, 91, 254, 3, 2);
      this.glColor((float)(color.x * lightness), (float)(color.y * lightness), (float)(color.z * lightness), 1.0F);
      this.blit(x, y, 94, 254, 3, 2);
      this.glColor((float)((color.x - contrast) * lightness), (float)((color.y - contrast) * lightness), (float)((color.z - contrast) * lightness), 1.0F);
      this.blit(x, y, 97, 254, 3, 2);
   }
}
