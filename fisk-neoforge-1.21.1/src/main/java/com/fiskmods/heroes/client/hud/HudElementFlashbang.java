package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementFlashbang (1.7.10): tela branca enquanto dura o efeito FLASHBANG.
 * Adaptacao 1.21.1: quad GL vira fill de tela cheia em GuiGraphics.
 */
public class HudElementFlashbang extends HudElement {
   private StatusEffect effect;

   public HudElementFlashbang(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HELMET && this.effect != null) {
         float f = this.effect.duration - partialTicks;
         float alpha = Math.min(f / 20.0F, 0.9F + Mth.sin(f / 8.0F) * 0.1F);
         int a = Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F);
         this.setupAlpha();
         this.graphics.fill(0, 0, width, height, a << 24 | 0xFFFFFF);
         this.finishAlpha();
      }

      return true;
   }

   @Override
   public void updateTick() {
      this.effect = StatusEffect.get(this.mc.player, StatEffect.FLASHBANG);
   }
}
