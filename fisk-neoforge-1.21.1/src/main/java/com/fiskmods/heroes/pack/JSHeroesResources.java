package com.fiskmods.heroes.pack;

/**
 * Port fiel de JSHeroesResources (1.7.10): sincronização de recursos do cliente (reload de resource packs) —
 * estrutura fiel; implementação cliente integral na fase 4 (usa Minecraft/SHReflection/SHResourceHandler).
 */
public enum JSHeroesResources {
   INSTANCE;

   public static boolean doClientSync() {
      return false; // fiel: detecta troca de mundo — cliente na fase 4
   }

   public static void syncResources(HeroPackSerializer serializer, HeroPackEngine.ResourceReloadScope scope) {
      // fiel: aplica recursos do serializer no resource manager — cliente na fase 4
   }
}
