package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropColdGun extends AbstractRenderPropBeam {
   public RenderPropColdGun() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropColdGun> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropColdGun();
      }
   }
}
