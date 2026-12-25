package com.fiskmods.heroes.pack;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** Port fiel de HeroPackMinVersionException (1.7.10): versão mínima do mod — lógica original; log cliente na fase 4. */
public class HeroPackMinVersionException extends HeroPackException {
   public final String packName;
   public final String minVersion;

   public HeroPackMinVersionException(String message, String packName, String minVersion) {
      super(message);
      this.packName = packName;
      this.minVersion = minVersion;
   }

   public void logError(Consumer<Component> logger) {
      // fiel: mensagem traduzida — cliente na fase 4
   }
}
