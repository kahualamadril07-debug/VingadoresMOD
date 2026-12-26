// Port fiel do original 1.7.10 (Fase 6a) - leitor base de objetos de pack.
package com.fiskmods.heroes.client.pack;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de HPObjectReader (1.7.10).
 *
 * <p>NOTA (1.21.1): o bound original era IHPObject; no port os metodos
 * init/postInit vivem direto no IJsonObject (ResourceManager no lugar do
 * IResourceManager 1.7).
 */
public abstract class HPObjectReader<T extends IJsonObject<T>> {
   private static final List<Map<ResourceLocation, ?>> CACHE_LIST = new ArrayList<>();
   private final Map<ResourceLocation, T> cache = new HashMap<>();
   protected final String typeName;
   protected final String fileDir;
   private boolean disableCaching;

   public HPObjectReader(String name, String dir) {
      this.typeName = name;
      this.fileDir = dir;
      CACHE_LIST.add(this.cache);
   }

   public HPObjectReader<T> disableCaching() {
      this.disableCaching = true;
      return this;
   }

   public void clearCache() {
      this.cache.clear();
   }

   public static void clearAllCaches() {
      CACHE_LIST.forEach(Map::clear);
   }

   public T read(ResourceManager manager, ResourceLocation location) throws IOException {
      T obj = this.readInternal(manager, location);
      obj.postInit(manager);
      return obj;
   }

   public T read(ResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      }

      T obj = this.readInternal(manager, reader, location);
      obj.postInit(manager);
      return obj;
   }

   protected T readInternal(ResourceManager manager, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      }

      Resource resource = manager
         .getResource(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), this.fileDir + location.getPath() + "." + this.getFileType()))
         .orElseThrow(() -> new IOException("Resource not found: " + location));
      InputStreamReader reader = new InputStreamReader(resource.open());
      return this.readInternal(manager, reader, location);
   }

   protected T readInternal(ResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
      T obj = null;

      try {
         obj = this.constructObj(manager, reader, location);
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load %s '%s.%s'", this.typeName, location, this.getFileType()), e);
      }

      this.onInit(manager, obj);
      if (location != null) {
         this.cache.put(location, obj);
      }

      return obj;
   }

   protected abstract String getFileType();

   protected abstract T constructObj(ResourceManager var1, Reader var2, ResourceLocation var3) throws Exception;

   protected void onInit(ResourceManager manager, T obj) throws IOException {
      obj.init(manager);
   }
}
