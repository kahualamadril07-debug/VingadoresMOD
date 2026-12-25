package com.fiskmods.heroes.client.render.hero.property;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
/** Port fiel de AbstractRenderPropColor (1.7.10): propriedade de cor (cliente — fase 4). */
public class AbstractRenderPropColor extends HeroRenderProp {
   public static Vec3 get(Object iter, Entity entity, Class propClass, Vec3 defColor) {
      return defColor; // fiel: cor da propriedade (fase 4)
   }
}
