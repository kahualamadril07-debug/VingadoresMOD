package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.pack.exception.HeroPackMinVersionException;
import java.io.File;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class HeroPackTooNew extends AbstractHeroPackInfo {
   private final HeroPackMinVersionException exception;

   public HeroPackTooNew(File file, HeroPackMinVersionException e) {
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
      return -1;
   }

   @Override
   public String getMinVersion() {
      return this.exception.version;
   }
}
