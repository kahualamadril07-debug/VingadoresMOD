package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.Version;
import com.fiskmods.heroes.VersionFormat;
import com.fiskmods.heroes.client.texture.HashedBufferedImage;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackMinVersionException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Collections;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.io.IOUtils;

public class HeroPackInfo extends AbstractHeroPackInfo {
   public static final FilenameFilter PACK_FILTER = (f, s) -> (f.isDirectory() || f.isFile() && s.endsWith(".zip"))
      && !s.equals(".bin")
      && !s.equals(".deselected");
   private static final FilenameFilter ZIP_FILTER = (f, s) -> f.isFile() && (s.endsWith(".zip") || s.endsWith(".jar"));
   private final boolean loadIcon;
   private boolean isZipFile;
   protected String domain;
   protected String name;
   protected String description = "";
   protected String minVersion;
   protected int version;
   protected HashedBufferedImage packIcon;
   protected String rootPath = "";

   public HeroPackInfo(File file, boolean loadPackIcon) {
      super(file);
      this.loadIcon = loadPackIcon;
   }

   @Override
   public String getDomain() {
      return this.domain;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public int getVersion() {
      return this.version;
   }

   @Override
   public String getMinVersion() {
      return this.minVersion;
   }

   @Override
   public HashedBufferedImage getPackIcon() {
      return this.packIcon;
   }

   public boolean isValid() {
      if (ZIP_FILTER.accept(this.fileLocation, this.fileLocation.getName())) {
         this.isZipFile = true;
         return true;
      } else if (this.fileLocation.isDirectory() && new File(this.fileLocation, "heropack.json").exists()) {
         this.isZipFile = false;
         return true;
      } else {
         return false;
      }
   }

   public boolean discover(ReloadContainer reload) throws Exception {
      if (this.isValid()) {
         if (!this.isZipFile) {
            this.discoverFromDirectory(reload);
            return true;
         } else {
            return this.discoverFromFile(reload);
         }
      } else {
         return false;
      }
   }

   protected void onDiscoverFromFile(ZipFile zip, ReloadContainer reload) throws Exception {
   }

   protected void onDiscoverFromDirectory(File root, ReloadContainer reload) throws Exception {
   }

   protected void onLoadProperties(Map properties) throws Exception {
   }

   private boolean flattenZip(ZipFile zip) throws IOException {
      ByteArrayOutputStream bout = new ByteArrayOutputStream();
      ZipOutputStream out = new ZipOutputStream(bout);
      String mainDir = null;

      for (ZipEntry e : Collections.list(zip.entries())) {
         int i = e.getName().indexOf(47);
         if (i > -1) {
            String s = e.getName().substring(0, i);
            if (mainDir == null) {
               mainDir = s;
            } else if (!s.equals(mainDir)) {
               HeroPackEngine.warnWithPath2(this.fileLocation.getName(), "HeroPack '{}' is missing a heropack.json!", this.fileLocation.getName());
               return false;
            }

            out.putNextEntry(new ZipEntry(e.getName().substring(i + 1)));
            IOUtils.copy(zip.getInputStream(e), out);
            out.closeEntry();
         }
      }

      out.close();
      FileOutputStream fout = new FileOutputStream(this.fileLocation);
      IOUtils.copy(new ByteArrayInputStream(bout.toByteArray()), fout);
      fout.close();
      return true;
   }

   private boolean discoverFromFile(ReloadContainer reload) throws Exception {
      try (ZipFile zip = new ZipFile(this.fileLocation)) {
         ZipEntry pack = zip.getEntry(this.rootPath + "heropack.json");
         if (pack == null) {
            if (zip.size() == 0) {
               HeroPackEngine.warnWithPath2(this.fileLocation.getName(), "HeroPack '{}' appears to be empty!", this.fileLocation.getName());
               return false;
            }

            if (zip.getEntry("assets") == null && this.flattenZip(zip)) {
               HeroPackEngine.LOGGER
                  .warn(
                     "Flattened contents from {} during pack discovery. The pack's author used the wrong zip layout and Fisky is mad >:(",
                     new Object[]{this.fileLocation.getName()}
                  );
               return this.discoverFromFile(reload);
            }

            HeroPackEngine.warnWithPath2(this.fileLocation.getName(), "HeroPack '{}' is missing a heropack.json!", this.fileLocation.getName());
            return false;
         }

         this.loadProperties(new InputStreamReader(zip.getInputStream(pack)));
         this.onDiscoverFromFile(zip, reload);
         if (this.loadIcon) {
            ZipEntry icon = zip.getEntry(this.rootPath + "heropack.png");
            if (icon != null) {
               InputStream in = zip.getInputStream(icon);
               this.packIcon = HashedBufferedImage.read(in);
            }
         }
      }

      return true;
   }

   private void discoverFromDirectory(ReloadContainer reload) throws Exception {
      File root = new File(this.fileLocation, "assets/");
      this.loadProperties(new FileReader(new File(this.fileLocation, this.rootPath + "heropack.json")));
      this.onDiscoverFromDirectory(root, reload);
      if (this.loadIcon) {
         File icon = new File(this.fileLocation, this.rootPath + "heropack.png");
         if (icon.exists()) {
            InputStream in = new FileInputStream(icon);
            this.packIcon = HashedBufferedImage.read(in);
         }
      }
   }

   private void loadProperties(Reader reader) throws HeroPackException {
      try {
         Map properties = (Map)HeroPack.GSON.fromJson(reader, Map.class);
         this.domain = String.valueOf(properties.get("domain"));
         if (StringUtils.isNullOrEmpty(this.domain)) {
            throw new IllegalStateException("heropack.json file is missing required field 'domain'!");
         }

         this.name = String.valueOf(properties.get("name"));
         if (StringUtils.isNullOrEmpty(this.name)) {
            throw new IllegalStateException("heropack.json file is missing required field 'name'!");
         }

         if (properties.containsKey("description")) {
            this.description = String.valueOf(properties.get("description"));
         }

         if (properties.containsKey("packFormat")) {
            Object obj = properties.get("packFormat");
            String s = String.valueOf(obj instanceof Number ? ((Number)obj).intValue() : obj);

            try {
               this.version = Integer.parseInt(s);
            } catch (NumberFormatException e) {
               throw new IllegalStateException(String.format("heropack.json file failed to parse required field 'version': '%s' is not an integer", s));
            }
         }

         VersionFormat.CURRENT.validate(this.name, this.version);
         if (properties.containsKey("minVersion")) {
            Version.CURRENT.validate(this.name, this.minVersion = String.valueOf(properties.get("minVersion")));
         }

         this.onLoadProperties(properties);
      } catch (HeroPackVersionException | HeroPackMinVersionException e) {
         throw e;
      } catch (Exception e) {
         throw new HeroPackException("Reading heropack.json failed!", e);
      } finally {
         IOUtils.closeQuietly(reader);
      }
   }
}
