// Port fiel do original 1.7.10 (Fase 6d) - textura derivada (in -> out com operacoes TextureOperation).
// NOTA (1.21.1): registro via TextureManager.register (func_110579_a do 1.7).
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.texture.StitchedTexture;
import com.fiskmods.heroes.client.texture.TextureOperation;
import com.fiskmods.heroes.common.Pair;
import com.google.common.collect.ImmutableList;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;

public class TexturePathModifier extends TexturePath {
   public final TexturePath pathIn;
   public final ImmutableList<Pair<TextureOperation, Object>> transforms;

   public TexturePathModifier(ResourceVarTx tx, String in, String out, List<Pair<TextureOperation, Object>> transforms) {
      super(tx, out);
      this.pathIn = TexturePath.of(tx, in);
      this.transforms = transforms != null ? ImmutableList.copyOf(transforms) : null;
   }

   public TexturePathModifier(ResourceVarTx tx, String in) {
      this(tx, in, null, null);
   }

   @Override
   public void load(TextureManager manager, ResourceVarTx tx, Map<String, String> perm) {
      Object[] args = perm.values().toArray();
      ResourceLocation out = ResourceLocation.parse(this.formatPath(args));
      if (this.pathIn != null && this.transforms != null) {
         ResourceLocation in = ResourceLocation.parse(this.pathIn.formatPath(args));
         // NOTA (1.21.1): o StitchedTexture do port nao recebe o tx (o load
         // das permutacoes sai do ResourceVarTx, nao da textura costurada)
         manager.register(out, new StitchedTexture(in, this.transforms, args));
         tx.load(manager, in);
      }

      tx.load(manager, out);
   }

   public static Function<ResourceVarTx, TexturePath> read(JsonReader in, String textureDir) throws IOException {
      String name = "";
      in.beginObject();
      List<Pair<TextureOperation, Object>> transforms = null;
      String textureIn = null;
      String textureOut = null;

      while (in.hasNext()) {
         JsonToken next = in.peek();
         if (next == JsonToken.NAME) {
            name = in.nextName();
         } else if (name.equals("in") && next == JsonToken.STRING) {
            textureIn = in.nextString();
         } else if (name.equals("out") && next == JsonToken.STRING) {
            textureOut = in.nextString();
         } else if (name.equals("transform") && next == JsonToken.BEGIN_ARRAY) {
            transforms = new LinkedList<>();
            in.beginArray();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.BEGIN_OBJECT) {
                  TextureOperation operation = null;
                  Object suppliedValue = null;
                  in.beginObject();

                  while (in.hasNext()) {
                     next = in.peek();
                     if (next == JsonToken.NAME) {
                        name = in.nextName();
                     } else if (name.equals("operation") && next == JsonToken.STRING) {
                        try {
                           operation = TextureOperation.valueOf(in.nextString());
                        } catch (IllegalArgumentException var10) {
                        }
                     } else {
                        if (name.equals("supply")) {
                           switch (next) {
                              case STRING:
                                 suppliedValue = in.nextString();
                                 continue;
                              case NUMBER:
                                 suppliedValue = in.nextDouble();
                                 continue;
                           }
                        }

                        in.skipValue();
                     }
                  }

                  if (operation != null && suppliedValue != null) {
                     transforms.add(Pair.of(operation, suppliedValue));
                  }

                  in.endObject();
               } else {
                  in.skipValue();
               }
            }

            in.endArray();
         } else {
            in.skipValue();
         }
      }

      in.endObject();
      if (!StringUtil.isBlank(textureIn) && !StringUtil.isBlank(textureOut) && transforms != null && !transforms.isEmpty()) {
         List<Pair<TextureOperation, Object>> list = transforms;
         String texIn = textureIn;
         String texOut = textureOut;
         return tx -> new TexturePathModifier(tx, texIn, texOut, list);
      } else {
         return null;
      }
   }
}
