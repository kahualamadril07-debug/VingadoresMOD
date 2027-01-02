package com.fiskmods.fisktag.client.render.weapon;

import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;

/** Port fiel de WeaponOverlay (fisktag 1.7.10): overlay de textura do renderer de arma. */
@Accessor("JS Renderer Resources")
public class WeaponOverlay {
   public final MultiTexture texture = MultiTexture.undefined();
   public float opacity = 1.0F;

   public WeaponOverlay() {
   }
}
