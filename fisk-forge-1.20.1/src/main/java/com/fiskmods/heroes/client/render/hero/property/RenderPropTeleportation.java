package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropTeleportation extends AbstractRenderPropCloud {
   public RenderPropTeleportation() {
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropTeleportation> {
      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTeleportation();
      }
   }
}
