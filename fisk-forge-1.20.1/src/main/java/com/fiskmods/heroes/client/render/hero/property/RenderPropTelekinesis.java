package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropTelekinesis extends AbstractRenderPropCloud {
   public RenderPropTelekinesis() {
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropTelekinesis> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTelekinesis();
      }
   }
}
