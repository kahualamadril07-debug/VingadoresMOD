package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.pack.js.JSScript;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.script.ScriptException;
import net.minecraft.network.chat.Component;

/**
 * Port fiel de Condition (1.7.10): condição de critério de nó do fabricador (script JS) — lógica original integral;
 * engine JS na fase 5.
 */
public class Condition {
   public final String key;
   public final FabricatorCriteria criteria;
   private final Component description;
   public final boolean ignoreRequirements;
   public final int minSuccessCount;
   private final JSScript script;
   private Function<String, String> transform;

   public Condition(String k, FabricatorCriteria crit, String s, Component desc, boolean ignoreReqs, int minCount) throws ScriptException {
      this.key = k;
      this.criteria = crit;
      this.script = JSScript.compile(s);
      this.description = desc;
      this.ignoreRequirements = ignoreReqs;
      this.minSuccessCount = minCount;
   }

   public String getDescriptionString() {
      return this.description != null ? this.description.getString() : "???";
   }

   private Condition bindTransform(String internalName, String localName) {
      Function<String, String> func = t -> t.equals(localName) ? internalName : t;
      this.transform = this.transform == null ? func : this.transform.andThen(func);
      return this;
   }

   public void bind(String key, Object value) {
      this.script.bind(this.transform.apply(key), value);
   }

   public int test() {
      try {
         Object obj = this.script.eval();
         if (obj instanceof Number) {
            return ((Number)obj).intValue();
         } else if (obj instanceof Boolean) {
            return (Boolean)obj ? 1 : 0;
         } else if (obj instanceof String) {
            return "true".equals(obj) ? 1 : 0;
         } else {
            return 0;
         }
      } catch (ScriptException e) {
         throw new RuntimeException(e);
      }
   }

   public static Condition read(JsonReader in, String key) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      Map<String, String> map = new HashMap<>();
      String script = null;
      FabricatorCriteria crit = null;
      Component desc = null;
      boolean ignoreReqs = false;
      int minCount = 1;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("trigger") && in.peek() == JsonToken.STRING) {
               crit = FabricatorCriteria.get(in.nextString());
               continue;
            }

            if (name.equals("description")) {
               desc = com.fiskmods.heroes.client.pack.json.JsonHelper.readChatComponent(in);
               continue;
            }

            if (name.equals("ignoreRequirements") && in.peek() == JsonToken.BOOLEAN) {
               ignoreReqs = in.nextBoolean();
               continue;
            }

            if (name.equals("minSuccessCount") && in.peek() == JsonToken.NUMBER) {
               minCount = (int)in.nextDouble();
               continue;
            }

            if (name.equals("condition") && in.peek() == JsonToken.BEGIN_OBJECT) {
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     name = in.nextName();
                     if (name.equals("check") && in.peek() == JsonToken.STRING) {
                        script = in.nextString();
                        continue;
                     }

                     if (name.equals("variables") && in.peek() == JsonToken.BEGIN_OBJECT) {
                        in.beginObject();

                        while (in.hasNext()) {
                           if (in.peek() == JsonToken.NAME) {
                              name = in.nextName();
                              if (in.peek() == JsonToken.STRING) {
                                 map.put(name, in.nextString());
                                 continue;
                              }
                           }

                           in.skipValue();
                        }

                        in.endObject();
                        continue;
                     }
                  }

                  in.skipValue();
               }

               in.endObject();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      if (script != null && crit != null) {
         try {
            Condition c = new Condition(key, crit, script, desc, ignoreReqs, minCount);
            map.forEach(c::bindTransform);
            return c;
         } catch (ScriptException e) {
            throw new RuntimeException("Failed to read script", e);
         }
      } else {
         return null;
      }
   }
}
