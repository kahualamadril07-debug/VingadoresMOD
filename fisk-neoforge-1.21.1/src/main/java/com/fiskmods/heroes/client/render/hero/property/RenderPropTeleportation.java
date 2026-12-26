// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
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
