// Port fiel do original 1.7.10 (Fase 6c) - holder de shape (linhas JSON inline).
// NOTA (1.21.1): o JsonShape.READER (lote json/shape) ainda nao foi portado —
// o valor fica null ate la; o parse das linhas inline e fiel.
package com.fiskmods.heroes.client.pack.js.hero;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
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
public class ShapeHolder extends ResourceHolder<JsonShape> {
   final List<ShapeHolder.Line> lines = new ArrayList<>();

   public ShapeHolder(String key) {
      super(key);
   }

   public ShapeHolder(ShapeHolder shape) {
      this(shape.key);
      this.value = shape.value;
      shape.lines.forEach(t -> this.lines.add(new ShapeHolder.Line(t)));
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Line JSON object")
   @Accessor.Desc("Loads and binds the specified JSON representation of a line object to this shape.\n\nCan only be invoked during the init() phase.")
   public ShapeHolder.Line bindLine(Object obj) {
      this.assertInit("bindLine");
      ShapeHolder.Line line = new ShapeHolder.Line((String)Preconditions.checkNotNull(JsonHelper.fromJSSafe(obj)));
      this.lines.add(line);
      return line;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      // NOTA: JsonShape.READER (lote json/shape) — original: this.value =
      // key == null ? null : JsonShape.READER.read(manager, new ResourceLocation(key))
      this.value = null;

      for (ShapeHolder.Line line : this.lines) {
         line.load();
      }
   }

   @Accessor("JS Renderer Resources")
   public static class Line {
      private final String raw;
      @Accessor.Desc("Offset of this line's start position in pixels, relative to its anchor point.")
      public final Point3f start = new Point3f();
      @Accessor.Desc("Offset of this line's end position in pixels, relative to its anchor point.")
      public final Point3f end = new Point3f();
      @Accessor.Desc("Width and height of this line in pixels.")
      public final Point2f size = new Point2f(1.0F, 1.0F);
      @Accessor.Desc("The seed used to generate \"random\" beam renderer aspects, like lightning. Set to a random value if left blank.")
      public Long seed;

      public Line(String raw) {
         this.raw = raw;
      }

      public Line(ShapeHolder.Line line) {
         this.raw = line.raw;
         this.start.set(line.start);
         this.end.set(line.end);
         this.size.set(line.size);
         this.seed = line.seed;
      }

      private void load() throws IOException {
         JsonReader in = new JsonReader(new StringReader(this.raw));
         Throwable var2 = null;

         try {
            if (in.peek() == JsonToken.BEGIN_OBJECT) {
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String name = in.nextName();
                     if (name.equals("seed") && in.peek() == JsonToken.NUMBER) {
                        this.seed = (long)in.nextDouble();
                        continue;
                     }

                     if (in.peek() == JsonToken.BEGIN_ARRAY) {
                        if (name.equals("start")) {
                           this.start.set(JsonHelper.readArray3f(in));
                           continue;
                        }

                        if (name.equals("end")) {
                           this.end.set(JsonHelper.readArray3f(in));
                           continue;
                        }

                        if (name.equals("size")) {
                           this.size.set(JsonHelper.readArray(in, new float[2], f -> f));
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
