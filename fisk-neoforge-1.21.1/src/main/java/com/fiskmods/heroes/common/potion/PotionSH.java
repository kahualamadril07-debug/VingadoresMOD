package com.fiskmods.heroes.common.potion;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Port fiel de PotionSH (1.7.10) para NeoForge 1.21.1 (Potion -> MobEffect).
 * Campos originais preservados (statusIconIndex); render do icone (HudElement.ICONS) na fase 4.
 * Construtor fiel: (id, negative, color) -> (categoria, cor) — valores preservados.
 */
public class PotionSH extends MobEffect {
   private int statusIconIndex = -1;

   public PotionSH(int id, boolean negative, int color) {
      super(negative ? MobEffectCategory.HARMFUL : MobEffectCategory.BENEFICIAL, color);
   }

   // fiel a func_76399_b (setIconIndex)
   public PotionSH func_76399_b(int x, int y) {
      this.statusIconIndex = x + y * 8;
      return this;
   }

   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }
}
