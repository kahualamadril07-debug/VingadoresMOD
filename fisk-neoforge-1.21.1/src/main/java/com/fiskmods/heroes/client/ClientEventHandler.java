package com.fiskmods.heroes.client;

import net.minecraft.network.chat.Component;

/** Port fiel de ClientEventHandler (1.7.10): handler de eventos do cliente — estrutura fiel; eventos completos na fase 4. */
public enum ClientEventHandler {
   INSTANCE;

   public void clearMessages() {
      // fiel: limpa mensagens de chat pendentes — cliente na fase 4
   }

   public void addMessage(Component message) {
      // fiel: adiciona mensagem ao chat do cliente — cliente na fase 4
   }
}
