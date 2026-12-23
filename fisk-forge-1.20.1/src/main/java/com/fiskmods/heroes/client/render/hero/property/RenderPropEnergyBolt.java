package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropEnergyBolt extends AbstractRenderPropColor {
   public RenderPropEnergyBolt() {
   }

   public static class Effect extends AbstractRenderPropColor.Effect<RenderPropEnergyBolt> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEnergyBolt();
      }
   }
}
