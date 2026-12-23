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
