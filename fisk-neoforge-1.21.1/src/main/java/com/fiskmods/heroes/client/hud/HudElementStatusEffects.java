package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Port fiel de HudElementStatusEffects (1.7.10): icones/nomes/duracoes dos efeitos, apos os icones de poder. */
public class HudElementStatusEffects extends HudElement {
   public HudElementStatusEffects(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      this.setupAlpha();

      for (StatusEffect status : StatusEffect.get(this.mc.player)) {
         StatEffect e = status.effect;
         if (status.duration >= 0) {
            int left = HudElementPowerIcons.xPos - (SHClientConfig.hudAlign.left ? -3 : 27);
            int top = HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 24);
            this.bindTexture(ICONS);
            this.blit(left, top, 0, 138, 24, 24);
            if (e != null) {
               if (e.hasStatusIcon()) {
                  int index = e.getStatusIconIndex();
                  int i = status.duration;
                  this.glColor(
                     1.0F, 1.0F, 1.0F, i <= 100 && i != 0 ? 0.5F + Mth.sin((i - partialTicks) * (float)Math.PI * 0.125F) * 0.5F : 1.0F
                  );
                  this.blit(left + 3, top + 3, index % 8 * 18, 162 + index / 8 * 18, 18, 18);
                  this.resetColor();
               }

               String s = e.getFormattedString(status);
               String s1 = e.getDurationString(status);
               this.drawString(s, left + (SHClientConfig.hudAlign.left ? 29 : -this.stringWidth(s) - 5), top + 3, -1);
               this.drawString(
                  s1,
                  left + (SHClientConfig.hudAlign.left ? 29 : -this.stringWidth(s1) - 5),
                  top + this.fontHeight() + 2,
                  -1
               );
            }

            HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 26 : -26);
         }
      }

      this.finishAlpha();
      return true;
   }
}
