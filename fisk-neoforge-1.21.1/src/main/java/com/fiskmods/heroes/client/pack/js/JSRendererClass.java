package com.fiskmods.heroes.client.pack.js;

import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.pack.js.hero.LoadableResource;
import com.fiskmods.heroes.client.pack.js.hero.ResourceType;
import com.fiskmods.heroes.client.pack.js.hero.TickableResource;
import com.fiskmods.heroes.client.pack.json.hero.ResourceMap;
import com.fiskmods.heroes.client.pack.json.hero.ResourceVar;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.js.JSClass;
import com.fiskmods.heroes.pack.js.JSClassReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.script.ScriptException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Port fiel de JSRendererClass (1.7.10): classe JS de renderer (recursos/extend/loadTextures).
 *  NOTA (1.21.1): IResourceManager vira ResourceManager; ResourceLocation por parse. */
public abstract class JSRendererClass<T extends JSRendererClass<T>> extends JSClass<T> {
   protected final ResourceMap resources = new ResourceMap(this.getTextureDir());
   protected List<InitializableResource> initQueue = new ArrayList<>();
   protected List<LoadableResource> loadQueue = new ArrayList<>();
   protected List<TickableResource> tickables = new ArrayList<>();

   protected JSRendererClass(ResourceManager manager, String s, T parent) throws ScriptException {
      super(manager, s, parent);
   }

   protected void load(ResourceManager manager, Minecraft mc) throws IOException {
      this.resources.load(manager, mc.getTextureManager());

      for (LoadableResource loadable : this.loadQueue) {
         HolderAccess.load(loadable, manager);
      }

      this.loadQueue = null;
   }

   protected abstract String getTextureDir();

   @Override
   protected void onInit() {
      this.initQueue.forEach(HolderAccess::init);
      this.initQueue = null;
   }

   protected void bindFunctions(ResourceManager manager, String s, T root) {
      super.bindFunctions(manager, s, root);
      this.script.bind("loadTextures", (Consumer<Map<String, String>>)root::loadTextures);
      this.script.bind("extend", (Consumer<String>)path -> this.extend(manager, path, root));
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames("path")
   @Accessor.ParamDescs("The namespaced path to the parent renderer file")
   @Accessor.Desc(
      "Extends a specified renderer file. By extending a file, you \"insert the code\" of it into your own, letting you refer to and override its functions. Extending a renderer does however not let you access any of its global variables.\n\nCan only be invoked in global scope."
   )
   private void extend(String path) {
   }

   private void extend(ResourceManager manager, String path, T root) {
      this.assertEval("extend");
      this.assertPreInit("extend");

      try {
         this.parent = this.getReader().readInternal(manager, ResourceLocation.parse(path), root);
      } catch (NoSuchMethodException | IOException | ScriptException e) {
         throw new RuntimeException(e);
      }
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames("path")
   @Accessor.ParamDescs("The namespaced path to the external file")
   @Accessor.Desc(
      "Implements a specified external file in the same directory. By implementing an external file, you gain access to an instance of it, letting you refer to its functions and global variables. You cannot override the functions of an implemented external file.\n\nCan only be invoked in global scope."
   )
   private void implement(String path) {
   }

   @Accessor.ForceInclude
   @Accessor.ParamNames("map")
   @Accessor.ParamDescs("The map of textures to load")
   @Accessor.Desc("Loads a key-value map of texture paths to be used elsewhere in the renderer.\n\nCan only be invoked in global scope.")
   protected void loadTextures(Map<String, String> map) {
      this.assertEval("loadTextures");
      this.assertPreInit("loadTextures");
      map.forEach((k, v) -> this.resources.put(k, new ResourceVar(v, this.getTextureDir())));
   }

   @Accessor.ParamNames({"type", "key"})
   @Accessor.ParamDescs({"The resource type of the resource to be created", "The namespaced path for the resource to load"})
   @Accessor.Desc("Creates and loads a new resource object of the specified type, from the specified path.\n\nCan only be invoked during the init() phase.")
   public InitializableResource createResource(String type, String key) {
      this.assertInit("createResource");

      try {
         InitializableResource resource = ResourceType.valueOf(type).factory.apply(key);
         this.initQueue.add(resource);
         this.loadQueue.add(resource);
         if (resource instanceof TickableResource) {
            this.tickables.add((TickableResource)resource);
         }

         return resource;
      } catch (IllegalArgumentException e) {
         throw new IllegalArgumentException(String.format("Unknown resource type '%s'", type), e);
      }
   }

   @Accessor.ParamNames("resource")
   @Accessor.ParamDescs("The resource object to be unbound")
   @Accessor.Desc("Unbinds and unloads a prior created resource object.\n\nCan only be invoked during the init() phase.")
   public void unbindResource(InitializableResource resource) {
      this.assertInit("unbindResource");
      this.initQueue.remove(resource);
      this.loadQueue.remove(resource);
      this.tickables.remove(resource);
   }
}
