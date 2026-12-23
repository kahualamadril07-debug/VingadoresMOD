package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.util.connection.NoCertificateException;
import com.fiskmods.heroes.util.connection.WebConnection;
import com.google.gson.Gson;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.io.IOUtils;

public class SoundIndexMap {
   public static final File INDEX_FILE = new File("sounds/indexes/fiskheroes.json");
   public static final File OBJECT_DIR = new File("sounds/", "fiskheroes");
   public static final File DEV_DIR = new File(OBJECT_DIR, "dev");
   public Map<String, Integer> versions = new HashMap<>();
   public Map<String, UUID> objects = new HashMap<>();

   public SoundIndexMap() {
   }

   public InputStream getInputStream(ResourceLocation location) throws FileNotFoundException {
      return new BufferedInputStream(new FileInputStream(new File(OBJECT_DIR, this.objects.get(location.toString()).toString())));
   }

   public boolean resourceExists(ResourceLocation location) {
      return this.objects.containsKey(location.toString());
   }

   public Set getResourceDomains() {
      return this.versions.keySet();
   }

   @Override
   public String toString() {
      return "SoundIndexMap [versions=" + this.versions + ", objects=" + this.objects + "]";
   }

   private static File getDevDir(String domain) {
      String s = System.getProperty("fiskheroes.devSounds." + domain);
      return s != null ? new File(s) : new File(DEV_DIR, domain);
   }

   public static SoundIndexMap downloadAndIndex(Map<String, SoundRepository> repos, boolean flushCache) throws IOException {
      try {
         Map<String, byte[]> data = new HashMap<>();
         Gson gson = new Gson();
         SoundIndexMap index;
         if (!INDEX_FILE.exists()) {
            INDEX_FILE.getParentFile().mkdirs();
            INDEX_FILE.createNewFile();
            index = new SoundIndexMap();
         } else {
            try (Reader reader = new FileReader(INDEX_FILE)) {
               if ((index = (SoundIndexMap)gson.fromJson(reader, SoundIndexMap.class)) == null) {
                  index = new SoundIndexMap();
               }
            }
         }

         Predicate<String> toRemove = t -> false;

         for (String domain : new HashSet<>(index.versions.keySet())) {
            if (!repos.containsKey(domain)) {
               index.versions.remove(domain);
               toRemove = toRemove.or(t -> t.startsWith(domain + ":"));
            }
         }

         for (Entry<String, SoundRepository> e : repos.entrySet()) {
            if (flushCache || index.versions.getOrDefault(e.getKey(), -1) != e.getValue().version) {
               Map<String, byte[]> newData = new HashMap<>();
               File dev = getDevDir(e.getKey());

               try {
                  if (dev.isDirectory()) {
                     collectFolderData(e.getKey(), dev, dev, newData);
                  } else {
                     downloadZipData(e.getKey(), e.getValue(), newData);
                  }

                  index.versions.put(e.getKey(), e.getValue().version);
                  toRemove = toRemove.or(t -> t.startsWith(e.getKey() + ":") && !newData.containsKey(t));
                  data.putAll(newData);
               } catch (SoundIndexMap.HttpException | NoCertificateException e1) {
                  IChatComponent c = new ChatComponentTranslation(
                     "commands.fiskheroes.reload.error.sounds.pack.http", new Object[]{e.getKey(), e1.getMessage()}
                  );
                  ClientEventHandler.INSTANCE.addMessage(c.setChatStyle(c.getChatStyle().setColor(EnumChatFormatting.RED)));
                  HeroPackEngine.LOGGER.error("Unable to download sounds for " + e.getKey(), e1);
               } catch (IOException e1) {
                  IChatComponent c = new ChatComponentTranslation("commands.fiskheroes.reload.error.sounds.pack", new Object[]{e.getKey()});
                  ClientEventHandler.INSTANCE.addMessage(c.setChatStyle(c.getChatStyle().setColor(EnumChatFormatting.RED)));
                  HeroPackEngine.LOGGER.error("Unable to download sounds for " + e.getKey(), e1);
               }
            }
         }

         for (String path : index.objects.keySet().stream().filter(toRemove).toArray(String[]::new)) {
            File file = new File(OBJECT_DIR, index.objects.remove(path).toString());
            file.delete();
            HeroPackEngine.LOGGER.debug("Deleted cached sound file: {}", new Object[]{file.getAbsolutePath()});
         }

         OBJECT_DIR.mkdirs();

         for (Entry<String, byte[]> e : data.entrySet()) {
            UUID uuid = UUID.nameUUIDFromBytes(e.getKey().getBytes());
            File file = new File(OBJECT_DIR, uuid.toString());
            index.objects.put(e.getKey(), uuid);

            try (OutputStream out = new FileOutputStream(file)) {
               out.write(e.getValue());
               out.flush();
            }
         }

         try (OutputStream out = new FileOutputStream(INDEX_FILE)) {
            out.write(gson.toJson(index).getBytes());
            out.flush();
         }

         return index;
      } catch (Exception e) {
         INDEX_FILE.delete();
         File[] files = OBJECT_DIR.listFiles(File::isFile);
         if (files != null) {
            for (File f : files) {
               f.delete();
            }
         }

         throw e;
      }
   }

   private static void downloadZipData(String domain, SoundRepository repo, Map<String, byte[]> map) throws SoundIndexMap.HttpException, NoCertificateException, IOException {
      HeroPackEngine.LOGGER.debug("Downloading {} sounds from {}", new Object[]{domain, repo.url});
      collectZipEntryData(domain, WebConnection.start(repo.url).orThrow(SoundIndexMap.HttpException::new).stream(), map);
      HeroPackEngine.LOGGER.debug("Successfully downloaded sounds for {}!", new Object[]{domain});
   }

   private static void collectFolderData(String domain, File root, File file, Map<String, byte[]> map) throws IOException {
      if (file.isDirectory()) {
         File[] files = file.listFiles();
         if (files != null) {
            for (File file1 : files) {
               collectFolderData(domain, root, file1, map);
            }
         }
      } else if (file.isFile()) {
         String s = file.getPath().substring(root.getPath().length() + 1);
         s = s.replace(File.separatorChar, '/');

         try (InputStream in = new FileInputStream(file)) {
            map.put(domain + ":" + s, IOUtils.toByteArray(in));
         }

         HeroPackEngine.LOGGER.debug("Detecting HeroPack sounds (dev): {}:{}", new Object[]{domain, s});
      }
   }

   public static void collectZipEntryData(String domain, InputStream in, Map<String, byte[]> map) throws IOException {
      ZipEntry e;
      try (ZipInputStream zip = new ZipInputStream(in)) {
         while ((e = zip.getNextEntry()) != null) {
            if (!e.isDirectory()) {
               map.put(domain + ":" + e.getName(), IOUtils.toByteArray(zip));
               HeroPackEngine.LOGGER.debug("Detecting HeroPack sounds (GitHub): {}:{}", new Object[]{domain, e.getName()});
            }
         }
      }
   }

   private static class HttpException extends IOException {
      public final int code;

      public HttpException(String message, int code) {
         super(code + ": " + message);
         this.code = code;
      }
   }
}
