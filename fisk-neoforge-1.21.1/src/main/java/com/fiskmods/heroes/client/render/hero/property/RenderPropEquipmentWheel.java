// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

public class RenderPropEquipmentWheel extends AbstractRenderPropColor {
   public RenderPropEquipmentWheel() {
   }

   public static class Effect extends AbstractRenderPropColor.Effect<RenderPropEquipmentWheel> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEquipmentWheel();
      }
   }
}
