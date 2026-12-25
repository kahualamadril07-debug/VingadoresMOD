package com.fiskmods.heroes.client.render.hero.property;

/** Port fiel de RenderPropEnergyManip (1.7.10): propriedade de feixe de energia (marcadora). */
public class RenderPropEnergyManip extends AbstractRenderPropColor {
   public RenderPropEnergyManip() {
   }

   public static class Effect {
      public Effect() {
      }

      public HeroRenderProp create() {
         return new RenderPropEnergyManip();
      }
   }
}
