package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFileHash;
import java.util.Objects;

/** Port fiel de MarketplaceInstallation (1.7.10): instalação local do marketplace — lógica original integral. */
public class MarketplaceInstallation implements FileInfo {
   public String domain;
   public String fileName;
   public String displayName;
   public String hash;
   public int size;
   public MarketplaceLicense license;

   public MarketplaceInstallation(String domain, CFFile file) {
      this.domain = domain;
      this.fileName = file.fileName;
      this.displayName = file.displayName;
      this.hash = file.getHash(CFFileHash.CFHashAlgorithm.MD5);
      this.size = file.fileLength;
      this.license = MarketplaceLicense.create(file.getLicense());
   }

   @Override
   public String fileName() {
      return this.fileName;
   }

   @Override
   public String displayName() {
      return this.displayName;
   }

   @Override
   public int size() {
      return this.size;
   }

   public boolean matches(CFFile file) {
      return Objects.equals(this.hash, file.getHash(CFFileHash.CFHashAlgorithm.MD5));
   }

   public boolean matchesLicense(MarketplaceInstallation installation) {
      return installation != null && Objects.equals(this.license, installation.license);
   }

   @Override
   public String toString() {
      return "MarketplaceInstallation [domain="
         + this.domain
         + ", fileName="
         + this.fileName
         + ", displayName="
         + this.displayName
         + ", hash="
         + this.hash
         + ", size="
         + this.size
         + ", license="
         + this.license
         + "]";
   }
}
