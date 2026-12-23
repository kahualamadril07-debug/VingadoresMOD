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
