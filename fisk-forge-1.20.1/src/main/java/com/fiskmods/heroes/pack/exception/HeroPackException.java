package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class HeroPackException extends Exception {
   public HeroPackException(String message, Exception e) {
      super(message, e);
   }

   public HeroPackException(String message) {
      super(message);
   }

   public void logError(Consumer<Component> logger) {
      Component message = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{this.getMessage()});
      message.getChatStyle().setColor(ChatFormatting.RED);
      logger.accept(message);
   }
}
