package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropLightningCast extends AbstractRenderPropBeam {
   public RenderPropLightningCast() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropLightningCast> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropLightningCast();
      }
   }
}
