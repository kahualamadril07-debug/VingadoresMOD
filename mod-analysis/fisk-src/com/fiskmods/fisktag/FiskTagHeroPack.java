package com.fiskmods.fisktag;

import com.fiskmods.heroes.pack.HeroPack;
import com.fiskmods.heroes.pack.HeroPackDomainFilter;
import java.io.File;

public class FiskTagHeroPack extends HeroPack {
   public FiskTagHeroPack(File file, boolean marketplace, HeroPackDomainFilter domainFilter) {
      super(file, marketplace, domainFilter);
      this.rootPath = "fisktag/";
   }

   @Override
   public boolean isHidden() {
      return true;
   }
}
