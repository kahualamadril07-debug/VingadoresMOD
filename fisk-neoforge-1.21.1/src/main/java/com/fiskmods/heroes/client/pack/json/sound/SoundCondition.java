package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.client.pack.json.BoolData;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;

// fiel: SoundCondition original (1.7.10) integral — condicao de inicio/continuacao de um som de pack (BoolData simples ou par start/continue)
public interface SoundCondition {
   SoundCondition ALWAYS = new SoundCondition() {
      @Override
      public boolean shouldStart(Entity entity, Object context) {
         return true;
      }

      @Override
      public boolean shouldContinue(Entity entity, Object context) {
         return true;
      }
   };

   boolean shouldStart(Entity var1, Object var2);

   boolean shouldContinue(Entity var1, Object var2);

   static SoundCondition read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return new SoundCondition.ImplSingle(BoolData.read(in));
      }

      BoolData start = BoolData.NULL;
      BoolData cont = BoolData.NULL;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("start")) {
               start = BoolData.read(in);
               continue;
            }

            if (name.equals("continue")) {
               cont = BoolData.read(in);
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new SoundCondition.Impl(start, cont);
   }

   class Impl implements SoundCondition {
      private final BoolData start;
      private final BoolData cont;

      public Impl(BoolData start, BoolData cont) {
         this.start = start;
         this.cont = cont;
      }

      @Override
      public boolean shouldStart(Entity entity, Object context) {
         return this.start.get(entity, context, true);
      }

      @Override
      public boolean shouldContinue(Entity entity, Object context) {
         return this.cont.get(entity, context, true);
      }
   }

   class ImplSingle implements SoundCondition {
      private final BoolData condition;

      public ImplSingle(BoolData condition) {
         this.condition = condition;
      }

      @Override
      public boolean shouldStart(Entity entity, Object context) {
         return this.condition.get(entity, context, true);
      }

      @Override
      public boolean shouldContinue(Entity entity, Object context) {
         return this.condition.get(entity, context, true);
      }
   }
}
