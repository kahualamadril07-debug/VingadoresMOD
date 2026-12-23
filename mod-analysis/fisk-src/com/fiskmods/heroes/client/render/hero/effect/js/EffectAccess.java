package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.render.hero.HeroRendererJS;

public class EffectAccess {
   public EffectAccess() {
   }

   public static void contextualize(HeroEffectJS effect, HeroRendererJS renderer) {
      effect.contextualize(renderer);
   }

   public static float getExtrude(HeroEffectChest effect) {
      return effect.extrude;
   }

   public static float getYOffset(HeroEffectChest effect) {
      return effect.yOffset;
   }
}
