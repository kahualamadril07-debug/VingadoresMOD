package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropEnergyBlast extends AbstractRenderPropBeam {
   public RenderPropEnergyBlast() {
   }

   public static class Effect extends AbstractRenderPropColor.Effect<RenderPropEnergyBlast> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEnergyBlast();
      }
   }
}
