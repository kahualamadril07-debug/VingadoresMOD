package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;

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
   public void logError(Consumer<IChatComponent> logger) {
      IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      IChatComponent line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.version", new Object[]{this.packName, this.version});
      line1.getChatStyle().setColor(EnumChatFormatting.RED);
      line2.getChatStyle().setColor(EnumChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
