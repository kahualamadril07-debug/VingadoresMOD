package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class HeroPackVersionException extends HeroPackException {
   public final String packName;
   public final String version;
   public final int format;

   public HeroPackVersionException(String message, String packName, String version, int format) {
      super(message);
      this.packName = packName;
      this.version = version;
      this.format = format;
   }

   @Override
   public void logError(Consumer<Component> logger) {
      Component line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      Component line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.version", new Object[]{this.packName, this.version});
      line1.getChatStyle().setColor(ChatFormatting.RED);
      line2.getChatStyle().setColor(ChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
