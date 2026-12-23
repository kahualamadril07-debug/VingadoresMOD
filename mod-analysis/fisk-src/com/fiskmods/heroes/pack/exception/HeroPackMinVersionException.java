package com.fiskmods.heroes.pack.exception;

import java.util.function.Consumer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

public class HeroPackMinVersionException extends HeroPackException {
   public final String packName;
   public final String version;

   public HeroPackMinVersionException(String message, String packName, String version) {
      super(message);
      this.packName = packName;
      this.version = version;
   }

   @Override
   public void logError(Consumer<IChatComponent> logger) {
      IChatComponent line1 = new ChatComponentTranslation("commands.fiskheroes.reload.error", new Object[]{""});
      IChatComponent line2 = new ChatComponentTranslation("commands.fiskheroes.reload.error.version.min", new Object[]{this.packName, this.version});
      line1.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      line2.func_150256_b().func_150238_a(EnumChatFormatting.RED);
      logger.accept(line1);
      logger.accept(line2);
   }
}
