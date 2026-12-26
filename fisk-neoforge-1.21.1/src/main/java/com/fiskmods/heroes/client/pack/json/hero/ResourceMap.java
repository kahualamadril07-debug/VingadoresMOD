// Port fiel do original 1.7.10 (Fase 6d) - mapa chave -> recurso de textura variavel de heroi.
// NOTA (1.21.1): func_71124_b(4 - slot) (indice de equipamento 1.7:
// 0 pes, 1 pernas, 2 peito, 3 cabeca, 4 mao principal) mapeado para
// EquipmentSlot equivalente.
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ResourceMap {
   private final JsonObjectReader<ResourceVarTx> reader;
   private Map<String, IResourceVar> resources = new HashMap<>();

   public ResourceMap(JsonObjectReader<ResourceVarTx> reader) {
      this.reader = reader;
   }

   public ResourceMap(String textureDir) {
      this(ResourceVarTx.getReader(textureDir));
   }

   public ResourceMap copy() {
      ResourceMap map = new ResourceMap(this.reader);
      map.resources.putAll(this.resources);
      return map;
   }

   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.resources.containsKey(key) ? this.resources.get(key).get(entity, stack) : null;
   }

   public ResourceLocation getResource(Entity entity, int slot, String key) {
      ItemStack stack = null;
      if (entity instanceof LivingEntity) {
         stack = ((LivingEntity)entity).getItemBySlot(switch (4 - slot) {
            case 0 -> EquipmentSlot.FEET;
            case 1 -> EquipmentSlot.LEGS;
            case 2 -> EquipmentSlot.CHEST;
            case 3 -> EquipmentSlot.HEAD;
            case 5 -> EquipmentSlot.OFFHAND;
            default -> EquipmentSlot.MAINHAND;
         });
      }

      return this.getResource(entity, stack, key);
   }

   public Set<String> getResourceKeys() {
      return this.resources.keySet();
   }

   public void put(String key, IResourceVar value) {
      this.resources.put(key, value);
   }

   public void inherit(ResourceMap parent) {
      Map<String, IResourceVar> map = this.resources;
      this.resources = new HashMap<>(parent.resources);
      this.resources.putAll(map);
   }

   public void load(ResourceManager manager, TextureManager textureManager) throws IOException {
      if (!this.resources.isEmpty()) {
         Set<Entry<String, IResourceVar>> txJsons = this.resources
            .entrySet()
            .stream()
            .filter(e -> e.getValue() instanceof ResourceVar && ((ResourceVar)e.getValue()).path.endsWith(".tx.json"))
            .collect(Collectors.toSet());
         if (!txJsons.isEmpty()) {
            for (Entry<String, IResourceVar> e : txJsons) {
               String path = ((ResourceVar)e.getValue()).path;
               ResourceLocation location = ResourceLocation.parse(path.substring(0, path.length() - 5));
               this.resources.put(e.getKey(), this.reader.read(manager, location));
            }
         }

         for (IResourceVar resource : this.resources.values()) {
            resource.load(textureManager);
            SHResourceHandler.listen(resource.getResources());
         }
      }
   }

   public static ResourceMap read(JsonReader in, String textureDir) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         ResourceMap map = new ResourceMap(textureDir);
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               ResourceVar resource = ResourceVar.read(in, textureDir);
               if (resource != null) {
                  map.resources.put(name, resource);
               }
            } else {
               in.skipValue();
            }
         }

         in.endObject();
         return map;
      } else {
         in.skipValue();
         return null;
      }
   }

   public interface Provider {
      ResourceLocation getResource(Entity var1, ItemStack var2, String var3);
   }
}
