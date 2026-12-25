package com.fiskmods.heroes.marketplace.curse.schemas;

import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.curse.CurseForge;
import java.io.FileNotFoundException;
import java.util.Date;
import java.util.List;

/** Port fiel de CFMod (1.7.10): mod do marketplace (schema) — lógica original integral. */
public class CFMod {
   public int id;
   public int downloadCount;
   public int mainFileId;
   public String name;
   public String summary;
   public CFAuthor[] authors;
   public Date dateReleased;
   public boolean allowModDistribution;
   public CFImage logo;
   public CFImage[] screenshots;
   private CFMod.Links links;
   private List<CFFileIndex> latestFilesIndexes;

   public CFMod() {
   }

   public static CFMod query(int id) throws MarketplaceException {
      return CurseForge.query(CFMod.Container.class, "/v1/mods/" + id, t -> t.data != null && t.data.id != 0).data;
   }

   public String getWebsiteUrl() {
      return this.links.websiteUrl;
   }

   public CFFileIndex mainFile() {
      CFFileIndex index = this.latestFilesIndexes.get(this.mainFileId);
      index.mod = this;
      return index;
   }

   public CFFileIndex latestFile() {
      CFFileIndex index = this.latestFilesIndexes.get(0);
      index.mod = this;
      return index;
   }

   public CFFileIndex latestFile(CFReleaseType releaseType) throws FileNotFoundException {
      CFFileIndex index = this.latestFilesIndexes
         .stream()
         .filter(t -> t.releaseType == releaseType)
         .findFirst()
         .orElseThrow(() -> new FileNotFoundException("No file found with release type " + releaseType));
      index.mod = this;
      return index;
   }

   @Override
   public String toString() {
      return "CFModResponse [id=" + this.id + ", downloadCount=" + this.downloadCount + ", name=" + this.name + ", summary=" + this.summary + "]";
   }

   private static class Container {
      private CFMod data;

      private Container() {
      }
   }

   private static class Links {
      public String websiteUrl;

      private Links() {
      }
   }
}
