// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropRepulsorBlast extends AbstractRenderPropBeam {
   public RenderPropRepulsorBlast() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropRepulsorBlast> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropRepulsorBlast();
      }
   }
}
