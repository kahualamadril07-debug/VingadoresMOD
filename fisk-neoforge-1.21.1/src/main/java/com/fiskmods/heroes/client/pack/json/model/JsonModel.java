// Port fiel do original 1.7.10 (Fase 6a) - leitura de modelo .tbl (zip com model.json).
package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.util.FileHelper;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * NOTA (1.21.1): IResourceManager/IResource viram ResourceManager/Resource.
 * O CACHE nunca e populado no original (leitura sempre relê o arquivo) —
 * comportamento mantido literalmente.
 */
public class JsonModel {
   public static final String MODEL_DIR = "models/tabula/";
   private static final Map<ResourceLocation, ITblModel> CACHE = new HashMap<>();
   private static final Pattern VERSION = Pattern.compile("\"projVersion\": *(\\d)");

   public JsonModel() {
   }

   public static void clearCache() {
      CACHE.clear();
   }

   public static ITblModel read(ResourceManager manager, ResourceLocation location) throws IOException {
      if (CACHE.containsKey(location)) {
         return CACHE.get(location);
      }

      try {
         Resource resource = manager
            .getResource(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), MODEL_DIR + location.getPath() + ".tbl"))
            .orElseThrow(() -> new IOException("Resource not found: " + location));
         BufferedReader reader = new BufferedReader(new InputStreamReader(getModelJsonStream(location, resource.open())));
         String s = FileHelper.readLines(reader);
         Matcher m = VERSION.matcher(s);
         if (m.find()) {
            Gson gson = new Gson();
            int i = Integer.valueOf(m.group(1));
            if (i > 4) {
               return (ITblModel)Preconditions.checkNotNull(gson.fromJson(s, Tbl5Model.class));
            } else if (i >= 2) {
               return (ITblModel)Preconditions.checkNotNull(gson.fromJson(s, TblModel.class));
            } else {
               throw new IllegalArgumentException("Unrecognized file version format: " + i);
            }
         } else {
            throw new IllegalArgumentException("Unable to locate file version format");
         }
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load tabula model '%s'", location), e);
      }
   }

   private static InputStream getModelJsonStream(ResourceLocation location, InputStream file) throws IOException {
      ZipInputStream zip = new ZipInputStream(file);

      ZipEntry entry;
      while ((entry = zip.getNextEntry()) != null) {
         if (entry.getName().equals("model.json")) {
            return zip;
         }
      }

      throw new RuntimeException("No model.json present in " + location.getPath() + ".tbl");
   }
}
