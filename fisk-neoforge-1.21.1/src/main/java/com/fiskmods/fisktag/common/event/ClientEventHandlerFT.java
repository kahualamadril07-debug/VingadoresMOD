package com.fiskmods.fisktag.common.event;

import com.fiskmods.heroes.common.hero.Hero;
import java.util.function.IntConsumer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel (decl) de ClientEventHandlerFT (fisktag 1.7.10): eventos de cliente do fisktag.
 * Stub fase 5 — sistema de armas fisktag completo lá.
 */
@OnlyIn(Dist.CLIENT)
public enum ClientEventHandlerFT {
   INSTANCE;

   // fiel: consumidor de scroll das armas FT (fase 5)
   public IntConsumer onScrollWheel(Hero hero) {
      return null;
   }
}
