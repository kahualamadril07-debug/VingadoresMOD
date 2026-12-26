// Port fiel do original 1.7.10 (Fase 6a) - leitor JSON de objetos de pack.
package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.util.LinkedList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

public class JsonObjectReader<T extends IJsonObject<T>> extends HPObjectReader<T> {
   private final LinkedList<ResourceLocation> hierarchy = new LinkedList<>();
   private final Class<T> typeClass;
   private final Gson gson;

   public JsonObjectReader(Class<T> type, String name, String dir, GsonBuilder builder) {
      super(name, dir);
      this.typeClass = type;
      this.gson = builder.create();
   }

   @Override
   protected String getFileType() {
      return "json";
   }

   protected T constructObj(ResourceManager manager, Reader reader, ResourceLocation location) throws Exception {
      T obj = (T) Preconditions.checkNotNull(this.gson.fromJson(reader, this.typeClass));
      this.hierarchy.add(location);
      return obj;
   }

   protected void onInit(ResourceManager manager, T obj) throws IOException {
      if (obj.getParent() != null) {
         ResourceLocation parentLocation = ResourceLocation.parse(obj.getParent());
         if (this.hierarchy.contains(parentLocation)) {
            throw new IOException(String.format("Infinite %s inheritance loop! %s", this.typeName, this.hierarchy));
         }

         obj.inherit(this.readInternal(manager, parentLocation));
      }

      super.onInit(manager, obj);
   }

   public T read(ResourceManager manager, ResourceLocation location) throws IOException {
      this.hierarchy.clear();
      return super.read(manager, location);
   }

   public T read(ResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
      this.hierarchy.clear();
      return super.read(manager, reader, location);
   }
}
