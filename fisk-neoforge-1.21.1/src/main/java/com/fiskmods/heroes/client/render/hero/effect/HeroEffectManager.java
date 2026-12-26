// Port fiel do original 1.7.10 (Fase 6e) - registro dos efeitos/props de heroi por chave.
// NOTA (1.21.1): so os efeitos ja portados sao registrados neste lote
// (cape, wingsuit, animation, arm_animation, invisibility); os demais
// registros entram com os lotes de efeitos/props correspondentes.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.render.hero.property.RenderPropOpacity;

public class HeroEffectManager {
   public HeroEffectManager() {
   }

   public static void register() {
      register("cape", HeroEffectCape.class);
      register("animation", HeroEffectAnimation.class);
      register("arm_animation", HeroEffectArmAnimation.class);
      register("wingsuit", HeroEffectWingsuit.class);
      register("invisibility", RenderPropOpacity.Effect.class);
   }

   private static void register(String key, Class<? extends HeroEffectJson> value) {
      HeroEffectJson.register("fiskheroes:" + key, value);
   }
}
