// Port fiel do original 1.7.10 (Fase 6e) - seletor de textura por variaveis/funcoes (constante/switch/wrapper).
// NOTA (1.21.1): o nome do item em heldItem sai de BuiltInRegistries.ITEM
// (delegate.name() do 1.7 nao existe mais).
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.google.common.base.Objects;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;

public abstract class TextureGetter {
   public static final Map<String, BiFunction<LivingEntity, Integer, String>> FUNCTIONS = new HashMap<>();
   public static final String RENDER_LAYER = "renderLayer";
   public static final String HELD_ITEM = "heldItem";
   public static final String WORN_HELMET = "wornHelmet";
   public static final String WORN_CHESTPLATE = "wornChestplate";
   public static final String WORN_LEGGINGS = "wornLeggings";
   public static final String WORN_BOOTS = "wornBoots";

   public TextureGetter() {
   }

   public static void registerFunctions() {
      FUNCTIONS.put("renderLayer", (entity, slot) -> SlotType.values()[slot].name());
      FUNCTIONS.put("heldItem", (entity, slot) -> entity.getMainHandItem() != null && !entity.getMainHandItem().isEmpty()
         ? String.valueOf(BuiltInRegistries.ITEM.getKey(entity.getMainHandItem().getItem()))
         : "null");
      String[] equipment = new String[]{"wornBoots", "wornLeggings", "wornChestplate", "wornHelmet"};

      for (int i = 0; i < equipment.length; i++) {
         int j = i;
         FUNCTIONS.put(equipment[i], (entity, slot) -> HeroIteration.getName(HeroTracker.getHeroIterFromArmor(entity, j)) + "");
      }
   }

   public abstract String getResult(Map<String, String> var1);

   public abstract Set<String> getFunctions(Set<String> var1);

   public static TextureGetter.Wrapper read(JsonReader in) throws IOException {
      return read(in, new TextureGetter.Wrapper());
   }

   private static TextureGetter.Wrapper read(JsonReader in, TextureGetter.Wrapper wrapper) throws IOException {
      in.beginObject();
      String name = "";

      while (in.hasNext()) {
         JsonToken next = in.peek();
         switch (next) {
            case NAME:
               name = in.nextName();
               break;
            case STRING:
               wrapper.map.put(name, new TextureGetter.Constant(in.nextString()));
               break;
            case BEGIN_OBJECT:
               wrapper.map.put(name, read(in, new TextureGetter.SwitchCase(name)));
               break;
            default:
               in.skipValue();
         }
      }

      in.endObject();
      return wrapper;
   }

   private static class Constant extends TextureGetter {
      public final String value;

      public Constant(String v) {
         this.value = v;
      }

      @Override
      public String getResult(Map<String, String> variables) {
         return this.value;
      }

      @Override
      public Set<String> getFunctions(Set<String> functions) {
         return functions;
      }

      @Override
      public String toString() {
         return String.format("Constant(\"%s\")", this.value);
      }
   }

   private static class SwitchCase extends TextureGetter.Wrapper {
      public final String function;

      public SwitchCase(String func) {
         this.function = !FUNCTIONS.containsKey(func) && !func.startsWith("vars:") ? null : func;
      }

      @Override
      public String getResult(Map<String, String> variables) {
         for (Entry<String, TextureGetter> e : this.map.entrySet()) {
            String key = e.getKey();
            TextureGetter value = e.getValue();
            if (this.function == null || key.equals("default") || variables.containsKey(this.function) && Objects.equal(key, variables.get(this.function))) {
               if (value instanceof TextureGetter.Constant) {
                  return ((TextureGetter.Constant)value).value;
               }

               if (value instanceof TextureGetter.SwitchCase) {
                  String result = ((TextureGetter.SwitchCase)value).getResult(variables);
                  if (result == null || !result.isEmpty()) {
                     return result;
                  }
               }
            }
         }

         return "";
      }

      @Override
      public String toString() {
         return String.format("Switch(%s)%s", this.function, this.map.toString());
      }
   }

   private static class Wrapper extends TextureGetter {
      public final Map<String, TextureGetter> map = new LinkedHashMap<>();

      private Wrapper() {
      }

      @Override
      public String getResult(Map<String, String> variables) {
         for (Entry<String, TextureGetter> e : this.map.entrySet()) {
            String key = e.getKey();
            TextureGetter value = e.getValue();
            if (!(value instanceof TextureGetter.Constant)) {
               if (value instanceof TextureGetter.SwitchCase) {
                  String result = ((TextureGetter.SwitchCase)value).getResult(variables);
                  if (result == null || !result.isEmpty()) {
                     return result;
                  }
               }
            } else if (key.equals("default")) {
               return ((TextureGetter.Constant)value).value;
            }
         }

         return "";
      }

      @Override
      public Set<String> getFunctions(Set<String> functions) {
         for (Entry<String, TextureGetter> e : this.map.entrySet()) {
            if (FUNCTIONS.containsKey(e.getKey()) || e.getKey().startsWith("tags:") || e.getKey().startsWith("vars:")) {
               functions.add(e.getKey());
            }

            e.getValue().getFunctions(functions);
         }

         return functions;
      }

      @Override
      public String toString() {
         return String.format("Wrapper%s", this.map.toString());
      }
   }
}
