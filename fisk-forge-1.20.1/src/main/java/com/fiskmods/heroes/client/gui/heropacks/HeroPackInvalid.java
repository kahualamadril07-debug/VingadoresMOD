package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import java.io.File;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class HeroPackInvalid extends AbstractHeroPackInfo {
   public HeroPackInvalid(File file) {
      super(file);
   }

   @Override
   public String getDomain() {
      return null;
   }

   @Override
   public String getName() {
      return this.fileLocation.getName();
   }

   @Override
   public String getDescription() {
      return EnumChatFormatting.RED + "Unable to read HeroPack";
   }

   @Override
   public int getVersion() {
      return -1;
   }
}
