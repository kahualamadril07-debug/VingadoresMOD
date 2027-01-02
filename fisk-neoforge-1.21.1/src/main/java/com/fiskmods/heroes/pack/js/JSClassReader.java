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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de JSClassReader (1.7.10): leitura/cache de classes JS de heropacks.
 *  NOTA (1.21.1): IResourceManager/IResource 1.7 viram ResourceManager/Resource modernos
 *  (getResource(loc).open()); ResourceLocation por namespace+path via fromNamespaceAndPath. */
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

   public T read(ResourceManager manager, ResourceLocation location, String name) throws IOException, ScriptException, NoSuchMethodException {
      T t = this.readInternal(manager, location, null);
      t.init(name);
      return t;
   }

   public T readInternal(ResourceManager manager, ResourceLocation location, T parent) throws IOException, ScriptException, NoSuchMethodException {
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

   protected Reader getReader(ResourceManager manager, ResourceLocation location) throws IOException {
      var resource = manager
         .getResource(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), this.classDir + location.getPath() + ".js"))
         .orElseThrow(() -> new IOException("Resource not found: " + location));
      return new InputStreamReader(resource.open());
   }

   public interface Constructor<T> {
      T construct(ResourceManager var1, String var2, T var3) throws ScriptException, NoSuchMethodException, IOException;
   }
}
