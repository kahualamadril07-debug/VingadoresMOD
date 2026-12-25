package com.fiskmods.heroes.client.pack.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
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
            default:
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
            default:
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
            default:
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
            default:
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
   public static <E extends Enum<E>> java.util.EnumSet<E> readEnumSet(JsonReader in, java.util.function.Function<String, E> valueOf) throws IOException {
      java.util.EnumSet<E> set = null;
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         set = java.util.EnumSet.noneOf((Class<E>)Enum.class);
         in.beginArray();
         while (in.hasNext()) {
            set.add(valueOf.apply(in.nextString()));
         }
         in.endArray();
      } else if (in.peek() == JsonToken.STRING) {
         set = java.util.EnumSet.of(valueOf.apply(in.nextString()));
      }
      return set;
   }

   // fiel: leitura de array de floats com conversor — usado por Leaping/Tentacles/AugmentSet
   public static float[] readArray(JsonReader in, float[] defValue, java.util.function.Function<Double, Float> converter) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         java.util.List<Float> list = new java.util.ArrayList<>();
         in.beginArray();
         while (in.hasNext()) {
            list.add(converter.apply(in.nextDouble()));
         }
         in.endArray();
         float[] out = new float[list.size()];
         for (int i = 0; i < out.length; i++) {
            out[i] = list.get(i);
         }
         return out;
      }
      return defValue;
   }

   // fiel: leitura de array generico com conversor
   public static <T> T[] readArray(JsonReader in, T[] defValue, java.util.function.Function<Double, T> converter) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         java.util.List<T> list = new java.util.ArrayList<>();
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
}
