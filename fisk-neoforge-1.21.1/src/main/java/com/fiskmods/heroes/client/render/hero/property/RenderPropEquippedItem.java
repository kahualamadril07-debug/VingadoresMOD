// Port fiel do original 1.7.10 (Fase 6g) - itens equipados renderizados sobre o modelo.
// NOTA (1.21.1): Point3f vira o shim util.VecMath.Point3f; EquipmentRenderer
// e o stub de registro (lote equipment render).
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonToString;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.equipment.EquipmentRenderer;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;

public class RenderPropEquippedItem extends HeroRenderProp {
   List<RenderPropEquippedItem.EquippedItem> items = new ArrayList<>();
   private String itemsRaw;
   @Accessor.Desc("The slot index of the equipment item to be rendered.")
   public int slotIndex;
   Map<EquipmentRenderer, Point3f> offsets = new HashMap<>();

   public RenderPropEquippedItem() {
   }

   @Accessor.ParamNames("obj")
   @Accessor.ParamDescs("Equipped item JSON object")
   @Accessor.Desc("Loads and binds the specified JSON representation of an equipped item object.\n\nCan only be invoked during the init() phase.")
   public HeroRenderProp setItems(Object obj) {
      this.assertInit("setItems");
      this.itemsRaw = JsonHelper.fromJSSafe(obj);
      return this;
   }

   @Accessor.ParamNames({"key", "x", "y", "z"})
   @Accessor.ParamDescs(
      {"The key of the equipment renderer to test for", "The X-coordinate to offset by", "The Y-coordinate to offset by", "The Z-coordinate to offset by"}
   )
   @Accessor.Desc("Sets the specified offset to be applied on top of the standard offset when the given equipment renderer ")
   public HeroRenderProp addOffset(String key, float x, float y, float z) {
      EquipmentRenderer renderer = EquipmentRenderer.REGISTRY.get(key);
      if (renderer != null) {
         this.offsets.put(renderer, new Point3f(x, y, z));
      }

      return this;
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
      if (this.itemsRaw != null) {
         JsonReader in = new JsonReader(new StringReader(this.itemsRaw));
         Throwable var3 = null;

         try {
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               in.beginArray();

               while (in.hasNext()) {
                  RenderPropEquippedItem.EquippedItem e = RenderPropEquippedItem.EquippedItem.read(in);
                  if (e != null) {
                     this.items.add(e);
                  }
               }

               in.endArray();
            }
         } catch (Throwable var12) {
            var3 = var12;
            throw var12;
         } finally {
            if (in != null) {
               if (var3 != null) {
                  try {
                     in.close();
                  } catch (Throwable var11) {
                     var3.addSuppressed(var11);
                  }
               } else {
                  in.close();
               }
            }
         }
      }
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropEquippedItem> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropEquippedItem();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("items") && next == JsonToken.BEGIN_ARRAY) {
            this.prop.itemsRaw = JsonToString.toString(in);
         } else if (name.equals("offsetFrom") && next == JsonToken.BEGIN_OBJECT) {
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  EquipmentRenderer renderer = EquipmentRenderer.REGISTRY.get(name = in.nextName());
                  if (renderer == null) {
                     HeroPackEngine.warnWithPath("Unknown Equipment Renderer '{}'", name);
                  } else if (in.peek() == JsonToken.BEGIN_ARRAY) {
                     this.prop.offsets.put(renderer, new Point3f(JsonHelper.readArray3f(in)));
                     continue;
                  }
               }

               in.skipValue();
            }

            in.endObject();
         } else {
            in.skipValue();
         }
      }
   }

   public static class EquippedItem {
      private BodyPart anchor = BodyPart.BODY;
      private float scale = 1.0F;
      public final Point3f offset = new Point3f();
      public final Point3f rotation = new Point3f();

      public EquippedItem() {
      }

      public BodyPart getAnchor() {
         return this.anchor;
      }

      public float getScale() {
         return this.scale;
      }

      public static RenderPropEquippedItem.EquippedItem read(JsonReader in) throws IOException {
         if (in.peek() != JsonToken.BEGIN_OBJECT) {
            return null;
         }

         RenderPropEquippedItem.EquippedItem e = new RenderPropEquippedItem.EquippedItem();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("anchor") && in.peek() == JsonToken.STRING) {
                  e.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
                  continue;
               }

               if (name.equals("scale") && in.peek() == JsonToken.NUMBER) {
                  e.scale = (float)in.nextDouble();
                  continue;
               }

               if (in.peek() == JsonToken.BEGIN_ARRAY) {
                  if (name.equals("offset")) {
                     e.offset.set(JsonHelper.readArray3f(in));
                     continue;
                  }

                  if (name.equals("rotation")) {
                     e.rotation.set(JsonHelper.readArray3f(in));
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         return e;
      }
   }
}
