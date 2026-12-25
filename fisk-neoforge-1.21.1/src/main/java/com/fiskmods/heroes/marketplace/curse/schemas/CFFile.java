package com.fiskmods.heroes.marketplace.curse.schemas;

import com.fiskmods.heroes.marketplace.FileInfo;
import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.curse.CurseDownloadManager;
import com.fiskmods.heroes.marketplace.curse.CurseForge;
import java.util.Date;

/** Port fiel de CFFile (1.7.10): arquivo do marketplace (schema) — lógica original integral. */
public class CFFile implements FileInfo {
   public final transient CurseDownloadManager downloadManager = new CurseDownloadManager(this);
   public int id;
   public int downloadCount;
   public int fileLength;
   public String fileName;
   public String displayName;
   public String downloadUrl;
   public Date fileDate;
   public CFReleaseType releaseType;
   public CFFileHash[] hashes;
   public CFModule[] modules;

   public CFFile() {
   }

   public static CFFile query(int modid, int fileid) throws MarketplaceException {
      return CurseForge.query(CFFile.Container.class, "/v1/mods/" + modid + "/files/" + fileid, t -> t.data != null && t.data.id != 0).data;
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
      return this.fileLength;
   }

   public boolean isAvailable() {
      return this.downloadUrl != null;
   }

   public String getHash(CFFileHash.CFHashAlgorithm algo) {
      for (CFFileHash hash : this.hashes) {
         if (hash.algo == algo) {
            return hash.value;
         }
      }

      return null;
   }

   public CFModule getLicense() {
      for (CFModule module : this.modules) {
         if ("LICENSE.txt".equals(module.name)) {
            return module;
         }
      }

      return null;
   }

   @Override
   public String toString() {
      return "CFFile [id="
         + this.id
         + ", releaseType="
         + this.releaseType
         + ", fileName="
         + this.fileName
         + ", displayName="
         + this.displayName
         + ", downloadUrl="
         + this.downloadUrl
         + "]";
   }

   private static class Container {
      private CFFile data;

      private Container() {
      }
   }
}
