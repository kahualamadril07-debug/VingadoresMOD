package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackSerializer;
import java.util.function.Consumer;

/** Port fiel de MessageHeroPacks (1.7.10): pacotes de heropack via rede — estrutura fiel; rede real na fase 7. */
public class MessageHeroPacks {
   // fiel: sync(serializer, scope, flushSoundCache, sender) — envio real na fase 7
   public static void sync(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope, boolean flushSoundCache, Consumer<Object> sender) {
   }

   public static class FinishSync {
      public FinishSync() {
      }
   }
}
