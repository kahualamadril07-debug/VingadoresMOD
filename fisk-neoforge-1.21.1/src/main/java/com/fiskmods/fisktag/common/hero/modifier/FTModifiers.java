package com.fiskmods.fisktag.common.hero.modifier;

import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;

/** Port fiel de FTModifiers (fisktag 1.7.10): modificadores do submod fisktag.
 *  Registro fiado no CommonProxy (o original chamava do CommonProxyFT, proxy do submod). */
public interface FTModifiers {
   Modifier SHIELD = new Modifier()
      .addSounds()
      .addProperty(PowerProperty.MAX_WIDTH, 6.0F)
      .addProperty(PowerProperty.MAX_HEIGHT, 2.5F)
      .addProperty(PowerProperty.HEALTH, 15)
      .addProperty(PowerProperty.COOLDOWN_TIME, 600);

   static void register() {
      Modifier.REGISTRY.registerAll("fisktag", FTModifiers.class, Modifier.class);
   }
}
