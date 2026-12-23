package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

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
   public void logError(Consumer<IChatComponent> logger) {
      IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      IChatComponent line2 = new ChatComponentTranslation(
         "commands.fiskheroes.reload.error.duplicate", new Object[]{this.domain, this.location1, this.location2}
      );
      line1.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      line2.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
