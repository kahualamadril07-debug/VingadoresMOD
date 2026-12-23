package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatFormatting;
import com.fiskmods.heroes.common.compat.Component;

public class HeroPackDuplicateException extends HeroPackException {
   public final String domain;
   public final String location1;
   public final String location2;

   public HeroPackDuplicateException(String message, String domain, String location1, String location2) {
      super(message);
      this.domain = domain;
      this.location1 = location1;
      this.location2 = location2;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      Component line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      Component line2 = new ChatComponentTranslation(
         "commands.fiskheroes.reload.error.duplicate", new Object[]{this.domain, this.location1, this.location2}
      );
      line1.getChatStyle().setColor(ChatFormatting.RED);
      line2.getChatStyle().setColor(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
