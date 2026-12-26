// Port fiel do original 1.7.10 (Fase 6c) - constelacao de beams (JSON inline) dos renderizadores JS.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.common.base.Preconditions;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.util.VecMath.Point2f;
import com.fiskmods.heroes.util.VecMath.Point3f;
import net.minecraft.server.packs.resources.ResourceManager;

@Accessor("JS Renderer Resources")
public class BeamConstlnHolder extends InitializableResource {
   final List<BeamConstlnHolder.Beam> beams = new ArrayList<>();

   public BeamConstlnHolder() {
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Beam JSON object")
   @Accessor.Desc("Loads and binds the specified JSON representation of a beam object to this constellation.\n\nCan only be invoked during the init() phase.")
   public BeamConstlnHolder.Beam bindBeam(Object obj) {
      this.assertInit("bindBeam");
      BeamConstlnHolder.Beam beam = new BeamConstlnHolder.Beam((String)Preconditions.checkNotNull(JsonHelper.fromJSSafe(obj)));
      this.beams.add(beam);
      return beam;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      for (BeamConstlnHolder.Beam beam : this.beams) {
         beam.load();
      }
   }

   @Accessor("JS Renderer Resources")
   public static class Beam {
      private final String raw;
      @Accessor.Desc("Offset of this beam in pixels, relative to its anchor point.")
      public final Point3f offset = new Point3f();
      @Accessor.Desc("First-person offset of this beam in pixels, relative to its anchor point.")
      public Point3f firstPerson;
      @Accessor.Desc("Width and height of this beam in pixels.")
      public final Point2f size = new Point2f(1.0F, 1.0F);
      @Accessor.Desc("The seed used to generate \"random\" beam renderer aspects, like lightning. Set to a random value if left blank.")
      public Long seed;
      BodyPart anchor;

      public Beam(String raw) {
         this.raw = raw;
      }

      public Beam(float x, float y, float z, float w, float h) {
         this.raw = null;
         this.offset.set(x, y, z);
         this.size.set(w, h);
      }

      public Beam() {
         this(0.0F, 0.0F, 0.0F, 1.0F, 1.0F);
      }

      public Beam(BeamConstlnHolder.Beam beam) {
         this.raw = null;
         this.offset.set(beam.offset);
         this.size.set(beam.size);
         this.seed = beam.seed;
         this.anchor = beam.anchor;
         if (beam.firstPerson != null) {
            this.firstPerson = new Point3f(beam.firstPerson);
         }
      }

      Point3f getOffset(boolean fp) {
         return fp && this.firstPerson != null ? this.firstPerson : this.offset;
      }

      private void load() throws IOException {
         if (this.raw != null) {
            JsonReader in = new JsonReader(new StringReader(this.raw));
            Throwable var2 = null;

            try {
               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        String name = in.nextName();
                        if (name.equals("anchor") && in.peek() == JsonToken.STRING) {
                           this.anchor = BodyPart.getOrDefault(in.nextString(), null);
                           continue;
                        }

                        if (name.equals("seed") && in.peek() == JsonToken.NUMBER) {
                           this.seed = (long)in.nextDouble();
                           continue;
                        }

                        if (in.peek() == JsonToken.BEGIN_ARRAY) {
                           if (name.equals("offset")) {
                              this.offset.set(JsonHelper.readArray3f(in));
                              continue;
                           }

                           if (name.equals("firstPerson")) {
                              this.firstPerson = new Point3f(JsonHelper.readArray3f(in));
                              continue;
                           }

                           if (name.equals("size")) {
                              this.size.set(JsonHelper.readArray2f(in));
                              continue;
                           }
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
               }
            } catch (Throwable var11) {
               var2 = var11;
               throw var11;
            } finally {
               if (in != null) {
                  if (var2 != null) {
                     try {
                        in.close();
                     } catch (Throwable var10) {
                        var2.addSuppressed(var10);
                     }
                  } else {
                     in.close();
                  }
               }
            }
         }
      }
   }
}
