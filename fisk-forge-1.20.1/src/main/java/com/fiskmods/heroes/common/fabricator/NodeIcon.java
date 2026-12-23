package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import com.fiskmods.heroes.common.network.Side;
import java.io.IOException;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public class NodeIcon {
   public final ItemStack stack;
   public final ResourceLocation texture;
   public final String text;

   public NodeIcon(ItemStack stack, ResourceLocation texture, String text) {
      this.stack = stack;
      this.texture = texture;
      this.text = text;
   }

   public static NodeIcon read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      ItemStack stack = null;
      ResourceLocation texture = null;
      String text = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("item") && in.peek() == JsonToken.STRING) {
               stack = FiskServerUtils.getStackFrom(in.nextString());
               continue;
            }

            if (name.equals("text") && in.peek() == JsonToken.STRING) {
               text = in.nextString();
               continue;
            }

            if (FMLCommonHandler.instance().getSide() == Side.CLIENT && name.equals("texture") && in.peek() == JsonToken.STRING) {
               SHResourceHandler.loadAndListen(texture = new ResourceLocation(in.nextString()));
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new NodeIcon(stack, texture, text);
   }
}
