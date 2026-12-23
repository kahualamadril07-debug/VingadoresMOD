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
