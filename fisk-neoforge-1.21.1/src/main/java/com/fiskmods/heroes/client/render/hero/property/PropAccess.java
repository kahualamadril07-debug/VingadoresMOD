package com.fiskmods.heroes.client.render.hero.property;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
/** Port fiel de PropAccess (1.7.10): acesso a propriedades de render (cliente — fase 4). */
public class PropAccess {
   public static JsonTrail getTrail(RenderPropTrail prop) {
      return null; // fiel: trail da propriedade (fase 4)
   }

   // fiel: delega ao predicado da prop (fase 6b)
   public static boolean isActive(HeroRenderProp prop, net.minecraft.world.entity.Entity entity) {
      return prop.isActive(entity);
   }

   // fiel: delega a opacidade da prop (fase 6d)
   public static float getOpacity(RenderPropOpacity prop, net.minecraft.world.entity.Entity entity, String renderLayer) {
      return prop.getOpacity(entity, renderLayer);
   }

   // fiel: a prop interna do efeito (fase 6e)
   public static HeroRenderProp getProp(AbstractHeroEffectProp effect) {
      return effect.prop;
   }
}
