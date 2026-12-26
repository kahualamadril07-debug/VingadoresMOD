// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropTelekinesis extends AbstractRenderPropCloud {
   public RenderPropTelekinesis() {
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropTelekinesis> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTelekinesis();
      }
   }
}
