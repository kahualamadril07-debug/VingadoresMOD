// Port fiel do original 1.7.10 (Fase 6d) - condicionais (vars:) de efeitos/props de heroi.
package com.fiskmods.heroes.client.pack.json.hero;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.Entity;

public class Conditionals {
   private Set<JsonHeroVar> conditionals;
   private Set<String> conditionalsQueue;

   public Conditionals() {
   }

   public boolean evaluate(Entity entity) {
      return this.conditionals != null ? this.conditionals.stream().allMatch(t -> t.test(entity, null)) : true;
   }

   public void read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         this.conditionalsQueue = new HashSet<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.STRING) {
               String s = in.nextString();
               if (s.startsWith("vars:")) {
                  this.conditionalsQueue.add(s.substring(5));
               } else if (s.startsWith("!vars:")) {
                  this.conditionalsQueue.add("!" + s.substring(6));
               }
            } else {
               in.skipValue();
            }
         }

         in.endArray();
      } else {
         in.skipValue();
      }
   }

   public void init(JsonHeroRenderer json) {
      if (this.conditionalsQueue != null && json.variables != null) {
         this.conditionals = new HashSet<>();
         this.conditionalsQueue.stream().filter(json.variables::containsKey).forEach(s -> this.conditionals.add(json.variables.get(s)));
      }
   }
}
