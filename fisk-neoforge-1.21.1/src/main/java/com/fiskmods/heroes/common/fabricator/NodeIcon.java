package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de NodeIcon (1.7.10): ícone de nó do fabricador (stack/textura/texto) — leitura JSON fiel integral;
 * renderização (SHResourceHandler) na fase 4.
 */
public class NodeIcon {
   public final ItemStack stack;
   public final String texture;
   public final Component text;

   public NodeIcon(ItemStack item, String tex, Component component) {
      this.stack = item;
      this.texture = tex;
      this.text = component;
   }

   public static NodeIcon read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      ItemStack item = null;
      String tex = null;
      Component component = null;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("item")) {
               item = FiskServerUtils.getStackFrom(in.nextString());
               continue;
            }

            if (name.equals("text")) {
               component = com.fiskmods.heroes.client.pack.json.JsonHelper.readChatComponent(in);
               continue;
            }

            if (name.equals("texture")) {
               tex = in.nextString();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new NodeIcon(item, tex, component);
   }
}
