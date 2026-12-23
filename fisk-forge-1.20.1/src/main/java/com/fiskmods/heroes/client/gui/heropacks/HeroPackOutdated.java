package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import java.io.File;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class HeroPackOutdated extends AbstractHeroPackInfo {
   private final HeroPackVersionException exception;

   public HeroPackOutdated(File file, HeroPackVersionException e) {
      super(file);
      this.exception = e;
   }

   @Override
   public String getDomain() {
      return null;
   }

   @Override
   public String getName() {
      return this.exception.packName;
   }

   @Override
   public String getDescription() {
      return EnumChatFormatting.RED + this.exception.getMessage();
   }

   @Override
   public int getVersion() {
      return this.exception.format;
   }
}
