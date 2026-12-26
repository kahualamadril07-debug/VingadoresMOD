package com.fiskmods.heroes.client.render.hero;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;

/** NOTA (Fase 6d): HeroRendererJson completo (506l — efeitos/passes/props do
 * renderer.json) entra no lote json/hero-renderer — stub apenas com os
 * membros declarados usados neste lote (json/model do HeroEffectJson);
 * getEffects/hasEffect reais ficam para esse lote (base devolve vazio). */
public class HeroRendererJson extends HeroRenderer {
   public JsonHeroRenderer json;
   public ModelBipedMultiLayer model;

   public HeroRendererJson() {
      super("fiskheroes");
   }
}
