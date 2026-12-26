// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropEnergyManip extends AbstractRenderPropBeam {
   public RenderPropEnergyManip() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropEnergyManip> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEnergyManip();
      }
   }
}
