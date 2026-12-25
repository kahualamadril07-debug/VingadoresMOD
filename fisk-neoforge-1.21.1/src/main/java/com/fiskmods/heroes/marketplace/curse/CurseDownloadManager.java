package com.fiskmods.heroes.marketplace.curse;

import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.util.ProgressTracker;
import com.fiskmods.heroes.util.connection.WebConnection;
import java.io.IOException;
import java.io.InputStream;

/** Port fiel de CurseDownloadManager (1.7.10): download de arquivos do CurseForge — lógica original integral. */
public class CurseDownloadManager {
   private final Object lock = new Object();
   public final CFFile file;
   private ProgressTracker tracker;

   public CurseDownloadManager(CFFile file) {
      this.file = file;
   }

   public ProgressTracker getTracker() {
      synchronized (this.lock) {
         return this.tracker;
      }
   }

   public boolean isInProgress() {
      synchronized (this.lock) {
         return this.tracker != null && !this.tracker.isComplete() && !this.tracker.isErrored();
      }
   }

   public synchronized InputStream start() throws MarketplaceException {
      if (this.isInProgress()) {
         throw new MarketplaceException("Download already in progress");
      }

      if (!this.file.isAvailable()) {
         throw new MarketplaceException("Download unavailable");
      }

      synchronized (this.lock) {
         this.tracker = new ProgressTracker(this.file.fileLength);
      }

      String url = this.file.downloadUrl;
      if (url.indexOf(32) > -1) {
         url = url.replace(" ", "%20");
      }

      try {
         return this.tracker
            .track(
               WebConnection.start(url)
                  .orThrow(
                     (message, code) -> new MarketplaceException("Could not connect to CurseForge file " + this.file.fileName + ": " + code + " " + message)
                  )
                  .stream()
            );
      } catch (IOException e) {
         synchronized (this.lock) {
            this.tracker = null;
         }

         throw new MarketplaceException("Could not connect to CurseForge file " + this.file.fileName + ": " + e, e);
      }
   }
}
