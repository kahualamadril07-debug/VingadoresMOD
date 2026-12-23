package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropEnergyProj extends AbstractRenderPropBeam {
   public RenderPropEnergyProj() {
   }

   public static class Effect extends AbstractRenderPropBeam.Effect<RenderPropEnergyProj> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEnergyProj();
      }
   }
}
