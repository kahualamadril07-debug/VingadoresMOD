package com.fiskmods.heroes.marketplace.curse.schemas;

import com.fiskmods.heroes.marketplace.MarketplaceException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Port fiel de CFFileIndex (1.7.10): índice de arquivos do marketplace — lógica original integral. */
public class CFFileIndex {
   public int fileId;
   public String filename;
   public CFReleaseType releaseType;
   CFMod mod;
   private final AtomicBoolean loading = new AtomicBoolean(false);
   private CFFile file;

   public CFFileIndex() {
   }

   public CFMod getMod() {
      return this.mod;
   }

   public CFFile getFile() {
      return this.file;
   }

   public boolean isLoading() {
      return this.loading.get();
   }

   public CFFile query() throws MarketplaceException {
      this.loading.set(true);
      this.file = CFFile.query(this.mod.id, this.fileId);
      this.loading.set(false);
      return this.file;
   }

   public CFFile getOrQueryNow() throws MarketplaceException {
      return this.file == null ? this.query() : this.file;
   }
}
