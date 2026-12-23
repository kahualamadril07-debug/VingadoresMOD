package com.fiskmods.heroes.pack.js;

import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import javax.script.Bindings;
import javax.script.ScriptException;
import net.minecraft.server.packs.resources.language.IResource;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class JSClassReader<T extends JSClass<T>> {
   final Map<ResourceLocation, String> cache = new HashMap<>();
   final Map<ResourceLocation, Bindings> global = new HashMap<>();
   private final JSClassReader.Constructor<T> constructor;
   private final String classDir;

   public JSClassReader(JSClassReader.Constructor<T> func, String dir) {
      this.constructor = func;
      this.classDir = dir;
   }

   public void clearCache() {
      this.cache.clear();
      this.global.clear();
   }

   public T read(IResourceManager manager, ResourceLocation location, String name) throws IOException, ScriptException, NoSuchMethodException {
      T t = this.readInternal(manager, location, null);
      t.init(name);
      return t;
   }

   public T readInternal(IResourceManager manager, ResourceLocation location, T parent) throws IOException, ScriptException, NoSuchMethodException {
      String s;
      if (this.cache.containsKey(location)) {
         s = this.cache.get(location);
      } else {
         String sx = FileHelper.readLines(new BufferedReader(this.getReader(manager, location)));
         s = JSArrowFuncConverter.convert(sx);
         this.cache.put(location, s);
      }

      T t = this.constructor.construct(manager, s, parent);
      t.eval();
      return t;
   }

   protected Reader getReader(IResourceManager manager, ResourceLocation location) throws IOException {
      IResource iresource = manager.getResource(new ResourceLocation(location.getResourceDomain(), this.classDir + location.getResourcePath() + ".js"));
      return new InputStreamReader(iresource.getInputStream());
   }

   public interface Constructor<T> {
      T construct(IResourceManager var1, String var2, T var3) throws ScriptException, NoSuchMethodException, IOException;
   }
}
