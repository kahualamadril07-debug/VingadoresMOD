// Port fiel do original 1.7.10 (Fase 6d) - textura variavel .tx.json (getters, permutacoes, dinamica).
// NOTA (1.21.1): StringUtils.isBlank -> StringUtil.isBlank; bind imediato ->
// getTexture (ver ResourceVar); JSVarInterpreter e stub NOTA do lote JS.
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class ResourceVarTx implements IResourceVar, IJsonObject<ResourceVarTx> {
   private static final Map<String, JsonObjectReader<ResourceVarTx>> READERS = new HashMap<>();
   public final Set<ResourceLocation> resources = new HashSet<>();
   public final String textureDir;
   private final ImmutableMap<String, ResourceVarTx.Getter> getters;
   private final Map<String, Integer> index = new HashMap<>();
   private final TexturePath path;
   private final boolean isDynamic;

   public static JsonObjectReader<ResourceVarTx> getReader(String textureDir) {
      return READERS.computeIfAbsent(textureDir, k -> {
         GsonBuilder factory = new GsonBuilder().registerTypeAdapter(ResourceVarTx.class, new ResourceVarTx.Adapter(textureDir));
         return new JsonObjectReader<>(ResourceVarTx.class, "tx.json texture", textureDir, factory);
      });
   }

   public ResourceVarTx(Function<ResourceVarTx, TexturePath> texture, Map<String, ResourceVarTx.Getter> getters, boolean dynamic, String textureDir) {
      this.getters = ImmutableMap.copyOf(getters);
      this.textureDir = textureDir;
      int i = 0;

      for (ResourceVarTx.Getter getter : getters.values()) {
         this.index.put(getter.name, ++i);
      }

      this.path = texture.apply(this);
      this.isDynamic = dynamic;
   }

   @Override
   public String getParent() {
      return null;
   }

   public void inherit(ResourceVarTx parent) throws IOException {
   }

   @Override
   public void load(TextureManager manager) {
      for (Map<String, String> perm : this.generatePermutations()) {
         this.path.load(manager, this, perm);
      }
   }

   void load(TextureManager manager, ResourceLocation loc) {
      manager.getTexture(loc);
      this.resources.add(loc);
   }

   @Override
   public ResourceLocation get(Entity entity, ItemStack stack) {
      if (entity != null) {
         return this.isDynamic ? this.compute(entity, stack) : SHResourceHandler.compute(this, entity, stack);
      } else {
         return TextureHelper.MISSING_TEXTURE;
      }
   }

   @Override
   public ImmutableSet<ResourceLocation> getResources() {
      return ImmutableSet.copyOf(this.resources);
   }

   public ResourceLocation compute(Entity entity, ItemStack stack) {
      Object[] args = new Object[this.getters.size()];
      UnmodifiableIterator<ResourceVarTx.Getter> var4 = this.getters.values().iterator();

      while (var4.hasNext()) {
         ResourceVarTx.Getter getter = var4.next();
         int i = this.indexOf(getter.name) - 1;
         args[Mth.clamp(i, 0, args.length - 1)] = getter.get(entity, stack);
      }

      return ResourceLocation.parse(this.path.formatPath(args));
   }

   public List<Map<String, String>> generatePermutations() {
      return this.generatePermutations(new LinkedList<>(this.getters.values()), new LinkedHashMap<>(), new LinkedList<>());
   }

   private List<Map<String, String>> generatePermutations(
      LinkedList<ResourceVarTx.Getter> getters, Map<String, String> map, List<Map<String, String>> permutations
   ) {
      if (!getters.isEmpty()) {
         ResourceVarTx.Getter getter = getters.poll();
         UnmodifiableIterator<String> var5 = getter.values.iterator();

         while (var5.hasNext()) {
            String s = var5.next();
            map.put(getter.name, s);
            this.generatePermutations(new LinkedList<>(getters), map, permutations);
         }
      } else {
         permutations.add(ImmutableMap.copyOf(map));
      }

      return permutations;
   }

   public int indexOf(String name) {
      return this.index.getOrDefault(name, -1);
   }

   public static class Adapter extends JsonTypeDeserializer<ResourceVarTx> {
      private final String textureDir;

      public Adapter(String textureDir) {
         this.textureDir = textureDir;
      }

      public ResourceVarTx deserialize(JsonReader in) throws IOException {
         String name = "";
         in.beginObject();
         Function<ResourceVarTx, TexturePath> texture = null;
         Map<String, ResourceVarTx.Getter> getters = null;
         boolean dynamic = false;

         while (in.hasNext()) {
            JsonToken next = in.peek();
            if (next == JsonToken.NAME) {
               name = in.nextName();
            } else if (name.equals("texture")) {
               if (next == JsonToken.STRING) {
                  String s = in.nextString();
                  if (!StringUtil.isBlank(s)) {
                     texture = tx -> new TexturePath(tx, s);
                     continue;
                  }
               } else if (next == JsonToken.BEGIN_OBJECT) {
                  texture = TexturePathModifier.read(in, this.textureDir);
                  continue;
               }

               in.skipValue();
            } else if (name.equals("getters") && next == JsonToken.BEGIN_OBJECT) {
               getters = new LinkedHashMap<>();
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String getterName = in.nextName();
                     if (!StringUtil.isBlank(getterName) && in.peek() == JsonToken.BEGIN_OBJECT) {
                        String key = null;
                        List<String> values = null;
                        in.beginObject();

                        while (in.hasNext()) {
                           if (in.peek() == JsonToken.NAME) {
                              name = in.nextName();
                              next = in.peek();
                              if (name.equals("key") && next == JsonToken.STRING) {
                                 key = in.nextString();
                                 continue;
                              }

                              if (name.equals("values")) {
                                 if (next == JsonToken.BEGIN_ARRAY) {
                                    values = new LinkedList<>();
                                    in.beginArray();

                                    while (in.hasNext()) {
                                       values.add(in.nextString());
                                    }

                                    in.endArray();
                                    continue;
                                 }

                                 if (next == JsonToken.BEGIN_OBJECT) {
                                    int min = 0;
                                    int max = 0;
                                    int step = 1;
                                    in.beginObject();

                                    while (in.hasNext()) {
                                       if (in.peek() == JsonToken.NAME) {
                                          name = in.nextName();
                                          if (in.peek() == JsonToken.NUMBER) {
                                             if (name.equals("min")) {
                                                min = (int)in.nextDouble();
                                                continue;
                                             }

                                             if (name.equals("max")) {
                                                max = (int)in.nextDouble();
                                                continue;
                                             }

                                             if (name.equals("step")) {
                                                step = (int)in.nextDouble();
                                                continue;
                                             }
                                          }
                                       }

                                       in.skipValue();
                                    }

                                    values = new LinkedList<>();

                                    for (int i = min; i <= max; i += step) {
                                       values.add(String.valueOf(i));
                                    }

                                    in.endObject();
                                    continue;
                                 }
                              }
                           }

                           in.skipValue();
                        }

                        if (!StringUtil.isBlank(key) && values != null && !values.isEmpty()) {
                           getters.put(getterName, new ResourceVarTx.Getter(getterName, key, values));
                        }

                        in.endObject();
                        continue;
                     }
                  }

                  in.skipValue();
               }

               in.endObject();
            } else if (name.equals("isDynamic") && next == JsonToken.BOOLEAN) {
               dynamic = in.nextBoolean();
            } else {
               in.skipValue();
            }
         }

         in.endObject();
         if (texture != null) {
            if (getters == null) {
               getters = new HashMap<>();
            }

            return new ResourceVarTx(texture, getters, dynamic, this.textureDir);
         } else {
            return null;
         }
      }
   }

   private static class Getter {
      private final String key;
      private final String name;
      private final ImmutableList<String> values;
      private JSVarInterpreter interpreter;

      public Getter(String name, String key, List<String> values) {
         this.key = key;
         this.name = name;
         this.values = ImmutableList.copyOf(values);
      }

      public Object get(Entity entity, ItemStack stack) {
         if (this.interpreter == null) {
            this.interpreter = JSVarInterpreter.create(this.key, false);
         }

         return this.interpreter.apply(entity);
      }

      @Override
      public String toString() {
         return String.format("{key=\"%s\", values=%s}", this.key, this.values);
      }
   }
}
