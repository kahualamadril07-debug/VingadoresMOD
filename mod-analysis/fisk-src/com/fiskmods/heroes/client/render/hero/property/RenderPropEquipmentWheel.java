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
