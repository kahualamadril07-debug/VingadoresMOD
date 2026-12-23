package com.fiskmods.heroes.client.pack.json;

import com.fiskmods.heroes.client.pack.HPObjectReader;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.util.LinkedList;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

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

   protected T constructObj(IResourceManager manager, Reader reader, ResourceLocation location) throws Exception {
      T obj = (T)Preconditions.checkNotNull(this.gson.fromJson(reader, this.typeClass));
      this.hierarchy.add(location);
      return obj;
   }

   protected void onInit(IResourceManager manager, T obj) throws IOException {
      if (obj.getParent() != null) {
         ResourceLocation parentLocation = new ResourceLocation(obj.getParent());
         if (this.hierarchy.contains(parentLocation)) {
            throw new IOException(String.format("Infinite %s inheritance loop! %s", this.typeName, this.hierarchy));
         }

         obj.inherit(this.readInternal(manager, parentLocation));
      }

      super.onInit(manager, obj);
   }

   public T read(IResourceManager manager, ResourceLocation location) throws IOException {
      this.hierarchy.clear();
      return super.read(manager, location);
   }

   public T read(IResourceManager manager, Reader reader, ResourceLocation location) throws IOException {
      this.hierarchy.clear();
      return super.read(manager, reader, location);
   }
}
