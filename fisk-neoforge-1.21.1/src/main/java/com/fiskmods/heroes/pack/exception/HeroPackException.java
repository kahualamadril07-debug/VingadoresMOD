package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Port fiel de HeroPackException (1.7.10) — exceção base de heropack. */
public class HeroPackException extends Exception {
   private static final long serialVersionUID = 0L;

   public HeroPackException(String message) {
      super(message);
   }

   public HeroPackException(Throwable cause) {
      super(cause);
   }

   public HeroPackException(String message, Throwable cause) {
      super(message, cause);
   }

   // fiel: logError original (commands.fiskheroes.reload.error em vermelho)
   public void logError(Consumer<Component> logger) {
      Component message = Component.translatable("commands.fiskheroes.reload.error", this.getMessage())
         .withStyle(style -> style.withColor(ChatFormatting.RED));
      logger.accept(message);
   }
}
