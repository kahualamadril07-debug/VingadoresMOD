package com.fiskmods.heroes.pack;

import com.google.gson.Gson;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de SoundIndexMap (1.7.10): índice de sons de heropack (download/cache) — lógica original integral;
 * mensagens de chat de erro na fase 4 (cliente).
 */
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
               } catch (HttpException | com.fiskmods.heroes.util.connection.NoCertificateException e1) {
                  // fiel: mensagem commands.fiskheroes.reload.error.sounds.pack.http — cliente na fase 4
                  HeroPackEngine.LOGGER.error("Unable to download sounds for " + e.getKey(), e1);
               } catch (IOException e1) {
                  // fiel: mensagem commands.fiskheroes.reload.error.sounds.pack — cliente na fase 4
                  HeroPackEngine.LOGGER.error("Unable to download sounds for " + e.getKey(), e1);
               }
            }
         }

         for (String path : index.objects.keySet().stream().filter(toRemove).toArray(String[]::new)) {
            File file = new File(OBJECT_DIR, index.objects.remove(path).toString());
            file.delete();
            HeroPackEngine.LOGGER.debug("Deleted cached sound file: {}", file.getAbsolutePath());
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

   private static void downloadZipData(String domain, SoundRepository repo, Map<String, byte[]> map) throws HttpException, com.fiskmods.heroes.util.connection.NoCertificateException, IOException {
      HeroPackEngine.LOGGER.debug("Downloading {} sounds from {}", domain, repo.url);
      collectZipEntryData(domain, com.fiskmods.heroes.util.connection.WebConnection.start(repo.url).orThrow(HttpException::new).stream(), map);
      HeroPackEngine.LOGGER.debug("Successfully downloaded sounds for {}!", domain);
   }

   // fiel: leitura do zip de sons (lógica original — extração de entradas "sounds/<domain>/...")
   private static void collectZipEntryData(String domain, InputStream stream, Map<String, byte[]> map) throws IOException {
      try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(stream)) {
         java.util.zip.ZipEntry entry;
         while ((entry = zip.getNextEntry()) != null) {
            String name = entry.getName();
            if (!entry.isDirectory() && name.startsWith("assets/")) {
               java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
               byte[] buffer = new byte[2048];
               int b;
               while ((b = zip.read(buffer)) > 0) {
                  out.write(buffer, 0, b);
               }

               map.put(domain + ":" + name.substring("assets/".length()), out.toByteArray());
            }
         }
      }
   }

   // fiel: coleta de pasta dev de sons
   private static void collectFolderData(String domain, File root, File dir, Map<String, byte[]> map) throws IOException {
      File[] files = dir.listFiles();
      if (files != null) {
         for (File f : files) {
            if (f.isDirectory()) {
               collectFolderData(domain, root, f, map);
            } else if (f.isFile()) {
               String path = f.getPath().substring(root.getPath().length() + 1).replace(File.separatorChar, '/');
               map.put(domain + ":" + path, java.nio.file.Files.readAllBytes(f.toPath()));
            }
         }
      }
   }

   // fiel: HttpException original
   public static class HttpException extends IOException {
      public HttpException(String message, int code) {
         super("HTTP " + code + ": " + message);
      }
   }
}
