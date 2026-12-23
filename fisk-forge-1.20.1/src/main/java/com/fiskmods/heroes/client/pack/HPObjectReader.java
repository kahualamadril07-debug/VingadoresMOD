package com.fiskmods.heroes.client.pack;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.packs.resources.language.IResource;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public abstract class HPObjectReader<T extends IHPObject<T>> {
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

   public T read(IResourceManager manager, ResourceLocation location) throws IOException {
      T obj = this.readInternal(manager, location);
      obj.postInit(manager);
      return obj;
   }

   public T read(IResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      }

      T obj = this.readInternal(manager, reader, location);
      obj.postInit(manager);
      return obj;
   }

   protected T readInternal(IResourceManager manager, ResourceLocation location) throws IOException {
      if (!this.disableCaching && this.cache.containsKey(location)) {
         return this.cache.get(location);
      }

      IResource iresource = manager.getResource(
         new ResourceLocation(location.getResourceDomain(), this.fileDir + location.getResourcePath() + "." + this.getFileType())
      );
      InputStreamReader reader = new InputStreamReader(iresource.getInputStream());
      return this.readInternal(manager, reader, location);
   }

   protected T readInternal(IResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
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

   protected abstract T constructObj(IResourceManager var1, Reader var2, ResourceLocation var3) throws Exception;

   protected void onInit(IResourceManager manager, T obj) throws IOException {
      obj.init(manager);
   }
}
