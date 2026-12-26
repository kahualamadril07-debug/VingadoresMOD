// Port fiel do original 1.7.10 (Fase 6g) - propriedade de render de heroi.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;

public class RenderPropLivery extends HeroRenderProp {
   public final MultiTexture texture = MultiTexture.empty();
   @Accessor.Desc("The weapon type to which the livery should apply.")
   public String weaponType;

   public RenderPropLivery() {
   }
}
