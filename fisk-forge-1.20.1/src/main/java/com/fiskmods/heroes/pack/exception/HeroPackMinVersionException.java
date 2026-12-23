package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatFormatting;
import com.fiskmods.heroes.common.compat.Component;

public class HeroPackMinVersionException extends HeroPackException {
   public final String packName;
   public final String version;

   public HeroPackMinVersionException(String message, String packName, String version) {
      super(message);
      this.packName = packName;
      this.version = version;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      Component line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      Component line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.version.min", new Object[]{this.packName, this.version});
      line1.getChatStyle().setColor(ChatFormatting.RED);
      line2.getChatStyle().setColor(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
