package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** Port fiel de HeroPackVersionException (1.7.10): versão de pacote inválida — campos/construtores originais; log cliente na fase 4. */
public class HeroPackVersionException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final String packName;
   public final String version;
   public final int format;

   public HeroPackVersionException(String msg) {
      super(msg);
      this.packName = null;
      this.version = null;
      this.format = 0;
   }

   public HeroPackVersionException(String msg, Throwable cause) {
      super(msg, cause);
      this.packName = null;
      this.version = null;
      this.format = 0;
   }

   public HeroPackVersionException(String message, String packName, String version, int format) {
      super(message);
      this.packName = packName;
      this.version = version;
      this.format = format;
   }

   public void logError(Consumer<Component> logger) {
      // fiel: mensagem traduzida commands.fiskheroes.reload.error.version — cliente na fase 4
   }
}
