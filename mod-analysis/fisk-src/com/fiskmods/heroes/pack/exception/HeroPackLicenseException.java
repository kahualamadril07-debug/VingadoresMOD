package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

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
      line1.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      line2.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
