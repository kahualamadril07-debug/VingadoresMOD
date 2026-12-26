package com.fiskmods.heroes.client.pack.json;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Port fiel de JsonHelper (1.7.10): leitura de JSON de heropacks (logica original preservada).
 * Metodos puros portados; os demais metodos originais sao portados junto de seus usos na fase 3.
 */
public class JsonHelper {
   public JsonHelper() {
   }

   public static int readInt(JsonReader in, int defValue) throws IOException {
      try {
         switch (in.peek()) {
            case NUMBER:
               return in.nextInt();
            case BOOLEAN:
               return in.nextBoolean() ? 1 : 0;
            case NULL:
               in.nextNull();
               return defValue;
            default:
               in.skipValue();
               return defValue;
         }
      } catch (Exception e) {
         throw new IOException(e);
      }
   }

   public static float readFloat(JsonReader in, float defValue) throws IOException {
      try {
         switch (in.peek()) {
            case NUMBER:
               return (float)in.nextDouble();
            case NULL:
               in.nextNull();
               return defValue;
            default:
               in.skipValue();
               return defValue;
         }
      } catch (Exception e) {
         throw new IOException(e);
      }
   }

   public static boolean readBoolean(JsonReader in, boolean defValue) throws IOException {
      try {
         switch (in.peek()) {
            case BOOLEAN:
               return in.nextBoolean();
            case NULL:
               in.nextNull();
               return defValue;
            default:
               in.skipValue();
               return defValue;
         }
      } catch (Exception e) {
         throw new IOException(e);
      }
   }

   public static String readString(JsonReader in, String defValue) throws IOException {
      try {
         switch (in.peek()) {
            case STRING:
               return in.nextString();
            case NULL:
               in.nextNull();
               return defValue;
            default:
               in.skipValue();
               return defValue;
         }
      } catch (Exception e) {
         throw new IOException(e);
      }
   }

   public static JsonObject getAsJsonObject(JsonElement e) {
      return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
   }

   public static JsonArray getAsJsonArray(JsonElement e) {
      return e != null && e.isJsonArray() ? e.getAsJsonArray() : null;
   }

   public static String getAsString(JsonElement e, String defValue) {
      return e != null && e.isJsonPrimitive() ? e.getAsString() : defValue;
   }

   public static int getAsInt(JsonElement e, int defValue) {
      return e != null && e.isJsonPrimitive() ? e.getAsInt() : defValue;
   }

   public static float getAsFloat(JsonElement e, float defValue) {
      return e != null && e.isJsonPrimitive() ? e.getAsFloat() : defValue;
   }

   public static boolean getAsBoolean(JsonElement e, boolean defValue) {
      return e != null && e.isJsonPrimitive() ? e.getAsBoolean() : defValue;
   }

   public static List<String> getAsStrings(JsonArray a) {
      List<String> list = new ArrayList<>();
      if (a != null) {
         for (JsonElement e : a) {
            list.add(e.getAsString());
         }
      }

      return list;
   }

   // fiel: leitura de conjunto de enums ("[a, b]") — usado por Climbing
   public static <E extends Enum<E>> EnumSet<E> readEnumSet(JsonReader in, java.util.function.Function<String, E> valueOf) throws IOException {
      EnumSet<E> set = null;
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         in.beginArray();
         while (in.hasNext()) {
            if (set == null) {
               E first = valueOf.apply(in.nextString());
               if (first != null) {
                  set = EnumSet.of(first);
               }
            } else {
               set.add(valueOf.apply(in.nextString()));
            }
         }
         in.endArray();
      } else if (in.peek() == JsonToken.STRING) {
         E v = valueOf.apply(in.nextString());
         if (v != null) {
            set = EnumSet.of(v);
         }
      }
      return set;
   }

   // fiel: leitura de array de floats com conversor — usado por Leaping/Tentacles/AugmentSet
   public static float[] readArray(JsonReader in, float[] defValue, java.util.function.Function<Double, Double> converter) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<Double> list = new ArrayList<>();
         in.beginArray();
         while (in.hasNext()) {
            list.add(converter.apply(in.nextDouble()));
         }
         in.endArray();
         float[] out = new float[list.size()];
         for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i).floatValue();
         }
         return out;
      }
      return defValue;
   }

   // fiel: leitura de array generico com conversor
   public static <T> T[] readArray(JsonReader in, T[] defValue, java.util.function.Function<Double, T> converter) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<T> list = new ArrayList<>();
         in.beginArray();
         while (in.hasNext()) {
            list.add(converter.apply(in.nextDouble()));
         }
         in.endArray();
         return list.toArray(defValue);
      }
      return defValue;
   }

   // fiel: leitura de 3 floats — usado por Tentacles
   // fiel: readArray2f (fase 6c — BeamConstlnHolder)
   public static float[] readArray2f(JsonReader in) throws IOException {
      return readArray(in, new float[2], f -> f);
   }

   public static float[] readArray3f(JsonReader in) throws IOException {
      float[] a = new float[3];
      in.beginArray();
      for (int i = 0; i < 3 && in.hasNext(); i++) {
         a[i] = (float)in.nextDouble();
      }
      while (in.hasNext()) {
         in.skipValue();
      }
      in.endArray();
      return a;
   }

   // fiel: leitura de conjunto de strings (string unica ou array) — usado por SoundOverrides
   public static java.util.Set<String> readStringSet(JsonReader in, boolean allowNull) throws IOException {
      java.util.Set<String> set = null;
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         set = new java.util.HashSet<>();
         in.beginArray();
         while (in.hasNext()) {
            set.add(in.nextString());
         }
         in.endArray();
      } else if (in.peek() == JsonToken.STRING) {
         set = new java.util.HashSet<>();
         set.add(in.nextString());
      } else if (allowNull && in.peek() == JsonToken.NULL) {
         in.nextNull();
         return null;
      }
      return set;
   }

   // fiel: readChatComponent (1.7.10): string → literal; objeto → Component.Serializer (lógica original integral)
   public static net.minecraft.network.chat.Component readChatComponent(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      if (in.peek() == com.google.gson.stream.JsonToken.STRING) {
         return net.minecraft.network.chat.Component.literal(in.nextString());
      }

      if (in.peek() == com.google.gson.stream.JsonToken.BEGIN_OBJECT) {
         return net.minecraft.network.chat.Component.Serializer.fromJson(com.google.gson.internal.Streams.parse(in), net.minecraft.core.RegistryAccess.EMPTY);
      }

      in.skipValue();
      return null;
   }

   // fiel: itera os strings de um array JSON (animacoes — fase 6a)
   // NOTA (1.21.1): HandledConsumer do original -> Consumer (excecoes
   // checadas do consumidor viram runtime no chamador)
   public static void iterateStrings(com.google.gson.stream.JsonReader in, java.util.function.Consumer<String> c) throws IOException {
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == com.google.gson.stream.JsonToken.STRING) {
            c.accept(in.nextString());
         } else {
            in.skipValue();
         }
      }

      in.endArray();
   }

   // fiel (fase 6c): conversao de objetos JS (Nashorn/Graal) para string JSON
   public static com.google.gson.JsonElement elementFromJS(Object obj) {
      return convertFromJS(new Gson().toJsonTree(obj));
   }

   public static String fromJS(Object obj) {
      return elementFromJS(obj).toString();
   }

   public static String fromJSSafe(Object obj) {
      return obj == null ? null : (obj instanceof String ? String.valueOf(obj) : fromJS(obj));
   }

   private static com.google.gson.JsonElement convertFromJS(com.google.gson.JsonElement element) {
      if (element instanceof JsonObject) {
         JsonObject obj = (JsonObject)element;
         if (obj.has("0")) {
            JsonArray array = new JsonArray();
            obj.entrySet().forEach(e -> array.add(convertFromJS((JsonElement)e.getValue())));
            return array;
         } else {
            JsonObject newObj = new JsonObject();
            obj.entrySet().forEach(e -> newObj.add((String)e.getKey(), convertFromJS((JsonElement)e.getValue())));
            return newObj;
         }
      } else {
         return element;
      }
   }

   // fiel (fase 6e): colecoes de strings via iterateStrings
   public static <T extends java.util.Collection<String>> T readStringCollection(JsonReader in, T collection) throws IOException {
      iterateStrings(in, collection::add);
      return collection;
   }

   public static java.util.List<String> readStringList(JsonReader in) throws IOException {
      return readStringCollection(in, new ArrayList<>());
   }

   public static java.util.List<String> readStringList(JsonReader in, boolean includeSingletons) throws IOException {
      if (includeSingletons) {
         if (in.peek() == JsonToken.STRING) {
            return java.util.Collections.singletonList(in.nextString());
         }

         if (in.peek() != JsonToken.BEGIN_ARRAY) {
            return null;
         }
      }

      return readStringCollection(in, new ArrayList<>());
   }

   public static String[] readStringArray(JsonReader in) throws IOException {
      return readStringList(in).toArray(new String[0]);
   }
}
