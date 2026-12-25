package com.fiskmods.heroes.client.render.hero.property;

/** Port fiel integral de RenderPropEquipmentWheel (1.7.10): propriedade de cor da roda de equipamento. */
public class RenderPropEquipmentWheel extends AbstractRenderPropColor {
   public RenderPropEquipmentWheel() {
   }

   public static class Effect {
      public Effect() {
      }

      public HeroRenderProp create() {
         return new RenderPropEquipmentWheel();
      }
   }
}
