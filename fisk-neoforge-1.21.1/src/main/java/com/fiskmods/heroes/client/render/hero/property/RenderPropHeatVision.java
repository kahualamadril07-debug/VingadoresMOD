// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropHeatVision extends AbstractRenderPropBeam {
   public RenderPropHeatVision() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropHeatVision> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropHeatVision();
      }
   }
}
