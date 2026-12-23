package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class HeroPackException extends Exception {
   public HeroPackException(String message, Exception e) {
      super(message, e);
   }

   public HeroPackException(String message) {
      super(message);
   }

   public void logError(Consumer<IChatComponent> logger) {
      IChatComponent message = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{this.getMessage()});
      message.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      logger.accept(message);
   }
}
