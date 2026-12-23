package com.fiskmods.heroes.common.network;

/**
 * Port fiel do SHNetworkManager (1.7.10). As demais mensagens do mod serao
 * registradas aqui conforme cada sistema for portado (fases 4-7).
 */
public class SHNetworkManager extends FiskNetworkWrapper {
   public static SHNetworkManager wrapper;

   private SHNetworkManager() {
      super("fiskheroes");
      this.registerMessage(MessageOnGround.class);
      // PORT-PENDENTE: demais ~50 mensagens entram nas fases 4-7 junto com
      // os sistemas que elas referenciam (herois, suits, gameboii, etc.)
   }

   public static void registerPackets() {
      wrapper = new SHNetworkManager();
   }
}
