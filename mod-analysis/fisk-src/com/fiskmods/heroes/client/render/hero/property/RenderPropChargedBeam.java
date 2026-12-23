package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropChargedBeam extends AbstractRenderPropBeam {
   public RenderPropChargedBeam() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropChargedBeam> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropChargedBeam();
      }
   }
}
