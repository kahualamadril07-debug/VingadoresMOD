// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropGravityManip extends AbstractRenderPropColor {
   public RenderPropGravityManip() {
   }

   public static class Effect extends AbstractRenderPropColor.Effect<RenderPropGravityManip> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropGravityManip();
      }
   }
}
