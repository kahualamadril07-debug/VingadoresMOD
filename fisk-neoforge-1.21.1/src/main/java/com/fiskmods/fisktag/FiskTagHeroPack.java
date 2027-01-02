package com.fiskmods.fisktag;

import com.fiskmods.heroes.pack.HeroPack;
import com.fiskmods.heroes.pack.HeroPackDomainFilter;
import java.io.File;

/**
 * Port fiel de FiskTagHeroPack (fisktag 1.7.10): pack de heróis embutido do fisktag (oculto).
 * NOTA (1.21.1): o `rootPath = "fisktag/"` do original é omitido — o `HeroPack` do port
 * não tem o campo (domínios resolvidos pelo modelo de packs moderno).
 */
public class FiskTagHeroPack extends HeroPack {
   public FiskTagHeroPack(File file, boolean marketplace, HeroPackDomainFilter domainFilter) {
      super(file, marketplace, domainFilter);
   }

   @Override
   public boolean isHidden() {
      return true;
   }
}
