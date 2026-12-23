package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementStatusEffects extends HudElement {
   public HudElementStatusEffects(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      boolean flag = this.mc.fontRendererObj.getUnicodeFlag();
      this.mc.fontRendererObj.setUnicodeFlag(true);
      this.setupAlpha();

      for (StatusEffect status : StatusEffect.get(this.mc.thePlayer)) {
         StatEffect e = status.effect;
         if (status.duration >= 0) {
            int left = HudElementPowerIcons.xPos - (SHClientConfig.hudAlign.left ? -3 : 27);
            int top = HudElementPowerIcons.yPos - (SHClientConfig.hudAlign.top ? 0 : 24);
            this.mc.getTextureManager().bindTexture(ICONS);
            this.drawTexturedModalRect(left, top, 0, 138, 24, 24);
            if (e != null) {
               if (e.hasStatusIcon()) {
                  int index = e.getStatusIconIndex();
                  int i = status.duration;
                  GL11.glColor4f(
                     1.0F, 1.0F, 1.0F, i <= 100 && i != 0 ? 0.5F + Mth.sin((i - partialTicks) * (float) Math.PI * 0.125F) * 0.5F : 1.0F
                  );
                  this.drawTexturedModalRect(left + 3, top + 3, index % 8 * 18, 162 + index / 8 * 18, 18, 18);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               }

               String s = e.getFormattedString(status);
               String s1 = e.getDurationString(status);
               this.drawString(this.mc.fontRendererObj, s, left + (SHClientConfig.hudAlign.left ? 29 : -this.mc.fontRendererObj.getStringWidth(s) - 5), top + 3, -1);
               this.drawString(
                  this.mc.fontRendererObj,
                  s1,
                  left + (SHClientConfig.hudAlign.left ? 29 : -this.mc.fontRendererObj.getStringWidth(s1) - 5),
                  top + this.mc.fontRendererObj.FONT_HEIGHT + 2,
                  -1
               );
            }

            HudElementPowerIcons.yPos = HudElementPowerIcons.yPos + (SHClientConfig.hudAlign.top ? 26 : -26);
         }
      }

      this.mc.fontRendererObj.setUnicodeFlag(flag);
      this.finishAlpha();
      return true;
   }
}
