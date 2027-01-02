package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.schematic.Schematic;
import com.fiskmods.heroes.util.connection.WebConnection;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.world.level.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Port fiel de FTConfigManager (fisktag 1.7.10): importação remota (GitHub raw) e local
 * (zip) de mapas das configurações do FiskTag.
 * NOTA (1.21.1): `data.func_76185_a()` (markDirty do WorldSavedData 1.7) é omitido — o
 * FTMapData do port não é SavedData (mesma NOTA do lote F9g); o `IOUtils.copy` vira
 * `transferTo`.
 */
public class FTConfigManager {
   public static final Logger LOGGER = LogManager.getLogger();
   private static final AtomicBoolean importing = new AtomicBoolean();

   public FTConfigManager() {
   }

   public static boolean isImporting() {
      return importing.get();
   }

   public static boolean importMaps(Level world, FiskTagConfig config) throws FTConfigException {
      try {
         if (!importing.compareAndSet(false, true)) {
            return false;
         }

         LOGGER.info("Starting import of maps for FiskTag configuration {}", config.getName());
         FTMapData data = FTMapData.get(world);

         for (FiskTagConfig.MapRepository repo : config.getMaps().values()) {
            FTMap map = importMap(config, repo);
            data.maps.put(map.identifier, map);
         }

         LOGGER.info("Finished configuration map import!");
         return true;
      } finally {
         importing.set(false);
      }
   }

   private static FTMap importMap(FiskTagConfig config, FiskTagConfig.MapRepository repo) throws FTConfigException {
      LOGGER.info("Importing '{}' from {} for key '{}'...", repo.path, repo.repository, repo.key);

      try {
         return readMap(
            WebConnection.start(repo.url)
               .orThrow((message, code) -> new FTConfigException("Could not connect to " + repo.repository + ": " + code + " " + message))
               .stream(),
            repo.globalId
         );
      } catch (FileNotFoundException e) {
         throw new FTConfigException("File not found in " + repo.globalId + ": " + e.getMessage(), e);
      } catch (IOException e) {
         throw new FTConfigException("Could not connect to " + repo.repository + ": " + e, e);
      }
   }

   public static FTMap readMap(InputStream in, String id) throws IOException {
      try (ZipInputStream zip = new ZipInputStream(in)) {
         FTMap map = null;
         Schematic schematic = null;

         ZipEntry e;
         while ((e = zip.getNextEntry()) != null) {
            if (e.getName().equals("map.json")) {
               ByteArrayOutputStream bout = new ByteArrayOutputStream();
               zip.transferTo(bout);
               map = FTMap.read(id, new InputStreamReader(new ByteArrayInputStream(bout.toByteArray())));
            } else if (e.getName().endsWith(".schematic")) {
               ByteArrayOutputStream bout = new ByteArrayOutputStream();
               zip.transferTo(bout);
               schematic = Schematic.read(new ByteArrayInputStream(bout.toByteArray()));
            }
         }

         if (map == null) {
            throw new FileNotFoundException("map.json");
         }

         if (schematic == null) {
            throw new FileNotFoundException("terrain.schematic");
         }

         map.loadSchematic(schematic);
         return map;
      }
   }
}
