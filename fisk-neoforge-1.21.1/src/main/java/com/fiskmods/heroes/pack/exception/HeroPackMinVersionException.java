package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** Port fiel de HeroPackMinVersionException (1.7.10): versão mínima do mod — campos/construtores originais; log cliente na fase 4. */
public class HeroPackMinVersionException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final String packName;
   public final String minVersion;

   public HeroPackMinVersionException(String msg) {
      super(msg);
      this.packName = null;
      this.minVersion = null;
   }

   public HeroPackMinVersionException(String msg, Throwable cause) {
      super(msg, cause);
      this.packName = null;
      this.minVersion = null;
   }

   public HeroPackMinVersionException(String message, String packName, String minVersion) {
      super(message);
      this.packName = packName;
      this.minVersion = minVersion;
   }

   public void logError(Consumer<Component> logger) {
      // fiel: mensagem traduzida — cliente na fase 4
   }
}
