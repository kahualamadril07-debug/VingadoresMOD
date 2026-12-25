package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;

public class HeroPackLicenseException extends HeroPackException {
   public final String domain;
   public final String location;

   public HeroPackLicenseException(String message, String domain, String location) {
      super(message);
      this.domain = domain;
      this.location = location;
   }

   @Override
   public void logError(Consumer<IChatComponent> logger) {
      IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      IChatComponent line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.license", new Object[]{this.domain, this.location});
      line1.getChatStyle().setColor(EnumChatFormatting.RED);
      line2.getChatStyle().setColor(EnumChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
