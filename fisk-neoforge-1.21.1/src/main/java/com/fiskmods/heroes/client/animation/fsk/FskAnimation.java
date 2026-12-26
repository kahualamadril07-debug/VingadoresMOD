package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.fsk.Compiler;
import com.fiskmods.fsk.CompilerException;
import com.fiskmods.fsk.Script;
import com.fiskmods.fsk.Var;
import com.fiskmods.heroes.util.FileHelper;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de FskAnimation (1.7.10): compila o script FSK, separa variaveis
 * data/data_N dos inputs do AnimationType e expoe save/load via getters/setters.
 *
 * <p>NOTA (1.21.1): IResourceManager/IResource viram ResourceManager/Resource
 * (getResource + open). O ramo .anim.json (JsonAnimation) foi omitido — o
 * sistema de leitura JSON (pack/json) entra em lote proprio.</p>
 */
public class FskAnimation<T> implements IAnimation<T> {
   public static final String MODEL_DIR = "models/animations/";
   private static final Map<AnimationType, Map<ResourceLocation, FskAnimation>> CACHE = new HashMap<>();
   private static final Pattern DATA = Pattern.compile("data_(\\d+)");
   public final String rawScript;
   private final Script script;
   private final AnimationType<T> animationType;
   private Consumer<T> save;
   private Consumer<T> load;
   private Var[] integratedVars;
   private Var[] dataVars = new Var[1];
   private float[] cachedData = new float[0];

   private FskAnimation(String string, AnimationType<T> type) throws CompilerException {
      this.script = Compiler.compile(this.rawScript = string);
      this.animationType = type;
   }

   @Override
   public void init(String[] varNames) {
      this.integratedVars = new Var[varNames.length];

      for (int i = 0; i < this.integratedVars.length; i++) {
         this.integratedVars[i] = this.script.assign(varNames[i], 0.0);
      }
   }

   @Override
   public void addListener(BiConsumer<String, double[]> listener) {
      this.script.addListener(listener);
   }

   @Override
   public void setup(T setup) {
      List<Consumer<T>> setters = new ArrayList<>();
      List<Consumer<T>> getters = new ArrayList<>();

      for (Var var : this.script.vars) {
         if (var.name.equals("data")) {
            this.dataVars[0] = var;
         } else {
            Matcher m = DATA.matcher(var.name);
            if (m.matches()) {
               try {
                  int i = Integer.parseInt(m.group(1));
                  if (i >= this.dataVars.length) {
                     Var[] vars = new Var[i + 1];
                     System.arraycopy(this.dataVars, 0, vars, 0, this.dataVars.length);
                     this.dataVars = vars;
                  }

                  this.dataVars[i] = var;
               } catch (NumberFormatException e) {
                  e.printStackTrace();
               }
            } else {
               this.animationType.setup(setup, var, getters, setters);
            }
         }
      }

      this.save = t -> setters.stream().forEach(u -> u.accept((T) t));
      this.load = t -> getters.stream().forEach(u -> u.accept((T) t));
   }

   @Override
   public void set(int index, double value) {
      if (this.integratedVars[index] != null) {
         this.integratedVars[index].accept(value);
      }
   }

   @Override
   public IAnimation<T> prime(float... data) {
      this.cachedData = data;
      return this;
   }

   @Override
   public IAnimation<T> acceptData() {
      for (int i = 0; i < Math.min(this.cachedData.length, this.dataVars.length); i++) {
         if (this.dataVars[i] != null) {
            this.dataVars[i].accept(this.cachedData[i]);
         }
      }

      return this;
   }

   @Override
   public void apply(T model) {
      this.acceptData();
      this.load.accept(model);
      this.script.run();
      this.save.accept(model);
   }

   @Override
   public void run() {
      this.script.run();
   }

   public FskAnimation<T> copy() throws IOException {
      try {
         return new FskAnimation<>(this.rawScript, this.animationType);
      } catch (CompilerException e) {
         throw new IOException(e);
      }
   }

   public static void clearCache() {
      CACHE.clear();
   }

   public static <T> IAnimation<T> read(ResourceManager manager, ResourceLocation location, AnimationType<T> type) throws IOException {
      if (location.getPath().endsWith(".anim.json")) {
         String s = location.toString();
         com.fiskmods.heroes.client.animation.json.JsonAnimation<T> anim =
            com.fiskmods.heroes.client.animation.json.JsonAnimation.getReader(type)
               .read(manager, ResourceLocation.parse(s.substring(0, s.length() - 5)));
         anim.load(manager, type);
         return anim.get();
      } else {
         return readInternal(manager, location, type);
      }
   }

   public static <T> FskAnimation<T> readInternal(ResourceManager manager, ResourceLocation location, AnimationType<T> type) throws IOException {
      Map<ResourceLocation, FskAnimation> cache = CACHE.computeIfAbsent(type, k -> new HashMap<>());
      if (cache.containsKey(location)) {
         return cache.get(location).copy();
      }

      try {
         Resource resource = manager
            .getResource(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "models/animations/" + location.getPath() + ".fsk"))
            .orElseThrow(() -> new IOException("Resource not found: " + location));
         BufferedReader reader = new BufferedReader(new InputStreamReader(resource.open()));
         String s = FileHelper.readLines(reader);
         FskAnimation<T> value = read(s, type);
         cache.put(location, value);
         return value;
      } catch (Exception e) {
         throw new IOException(String.format("Failed to load fsk animation '%s'", location), e);
      }
   }

   public static <T> FskAnimation<T> read(String string, AnimationType<T> type) throws IOException {
      try {
         return new FskAnimation<>(string, type);
      } catch (CompilerException e) {
         throw new IOException(e);
      }
   }
}
