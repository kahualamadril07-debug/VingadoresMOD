// Port fiel do original 1.7.10 (Fase 6e) - renderer de heroi definido por JSON (recursos, vars, efeitos, animacoes).
// NOTA (1.21.1): o AnimationType.BIPED do port le sobre ModelBipedMultiLayer
// (F6a) — cast unchecked p/ o BodyAnimation (HumanoidModel, F5b), mesma
// NOTA do AnimationHolder ate o lote hero-render unificar.
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.BodyAnimation;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson;
import com.fiskmods.heroes.client.render.hero.property.AbstractHeroEffectProp;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class JsonHeroRenderer implements IJsonObject<JsonHeroRenderer> {
   public static final String MODEL_DIR = "models/heroes/";
   public static final String TEXTURE_DIR = "textures/heroes/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonHeroRenderer.class, new JsonHeroRenderer.Adapter());
   public static final JsonObjectReader<JsonHeroRenderer> READER = new JsonObjectReader<>(JsonHeroRenderer.class, "Hero model", "models/heroes/", GSON_FACTORY);
   public String parent;
   private ResourceMap resources;
   public Map<String, JsonHeroVar> variables;
   public Map<String, HeroEffectJson> effects;
   public Map<String, AbstractHeroEffectProp> propertyEffects;
   private Map<String, String[]> animationKeys;
   public Map<String, BodyAnimation[]> animations = new HashMap<>();
   public Set<String> functions;
   public TextureGetter texture;
   public TextureGetter lights;
   public boolean[][] showModel;
   public boolean[] fixHatLayer;
   public String[] itemIcons;

   public JsonHeroRenderer() {
   }

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonHeroRenderer parent) {
      if (parent.resources != null) {
         if (this.resources == null) {
            this.resources = parent.resources.copy();
         } else {
            this.resources.inherit(parent.resources);
         }
      }

      if (parent.animationKeys != null) {
         if (this.animationKeys == null) {
            this.animationKeys = new HashMap<>(parent.animationKeys);
         } else {
            Map<String, String[]> map = this.animationKeys;
            this.animationKeys = new HashMap<>(parent.animationKeys);
            this.animationKeys.putAll(map);
         }
      }

      if (parent.variables != null) {
         if (this.variables == null) {
            this.variables = new HashMap<>(parent.variables);
         } else {
            Map<String, JsonHeroVar> map = this.variables;
            this.variables = new HashMap<>(parent.variables);
            this.variables.putAll(map);
         }
      }

      if (parent.effects != null) {
         if (this.effects == null) {
            this.effects = new HashMap<>(parent.effects);
         } else {
            Map<String, HeroEffectJson> map = this.effects;
            this.effects = new HashMap<>(parent.effects);
            this.effects.putAll(map);
         }
      }

      if (this.texture == null) {
         this.texture = parent.texture;
      }

      if (this.lights == null) {
         this.lights = parent.lights;
      }

      if (this.showModel == null) {
         this.showModel = parent.showModel;
      }

      if (this.fixHatLayer == null) {
         this.fixHatLayer = parent.fixHatLayer;
      }

      if (this.itemIcons == null) {
         this.itemIcons = parent.itemIcons;
      }
   }

   @Override
   public void init(ResourceManager manager) {
      this.functions = new HashSet<>();
      if (this.texture != null) {
         this.functions.addAll(this.texture.getFunctions(this.functions));
      }

      if (this.lights != null) {
         this.functions.addAll(this.lights.getFunctions(this.functions));
      }

      if (this.effects != null) {
         this.propertyEffects = new HashMap<>();
         this.effects.forEach((k, v) -> {
            v.init(this);
            if (v instanceof AbstractHeroEffectProp) {
               this.propertyEffects.put(k, (AbstractHeroEffectProp)v);
            }
         });
      }
   }

   public void load(ResourceManager manager, TextureManager textureManager) throws IOException {
      if (this.resources != null) {
         this.resources.load(manager, textureManager);
      }

      if (this.animationKeys != null) {
         for (Entry<String, String[]> e : this.animationKeys.entrySet()) {
            if (e.getValue() != null) {
               List<BodyAnimation> list = new ArrayList<>();

               for (String key : e.getValue()) {
                  IAnimation animation = FskAnimation.read(manager, ResourceLocation.parse(key), AnimationType.BIPED);
                  if (animation != null) {
                     list.add(new BodyAnimation(animation));
                  }
               }

               if (!list.isEmpty()) {
                  this.animations.put(e.getKey(), list.toArray(new BodyAnimation[0]));
               }
            }
         }
      }

      if (this.effects != null) {
         for (HeroEffectJson effect : this.effects.values()) {
            effect.load(this, manager, textureManager);
         }
      }
   }

   public ResourceLocation getResource(Entity entity, ItemStack stack, String key) {
      return this.resources != null ? this.resources.getResource(entity, stack, key) : null;
   }

   public ResourceLocation getResource(Entity entity, int slot, String key) {
      return this.resources != null ? this.resources.getResource(entity, slot, key) : null;
   }

   public Set<String> getResourceKeys() {
      return this.resources != null ? this.resources.getResourceKeys() : null;
   }

   public static class Adapter extends JsonTypeDeserializer<JsonHeroRenderer> {
      public Adapter() {
      }

      public JsonHeroRenderer deserialize(JsonReader in) throws IOException {
         JsonHeroRenderer renderer = new JsonHeroRenderer();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  renderer.parent = in.nextString();
                  continue;
               }

               if (name.equals("resources")) {
                  renderer.resources = ResourceMap.read(in, "textures/heroes/");
                  continue;
               }

               if (name.equals("animations") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.animationKeys = new HashMap<>();
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.STRING) {
                           renderer.animationKeys.put(name, new String[]{in.nextString()});
                           continue;
                        }

                        if (in.peek() == JsonToken.BEGIN_ARRAY) {
                           renderer.animationKeys.put(name, JsonHelper.readStringArray(in));
                           continue;
                        }

                        if (in.peek() == JsonToken.NULL) {
                           renderer.animationKeys.put(name, null);
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("vars") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.variables = new HashMap<>();
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.STRING) {
                           JsonHeroVar var = new JsonHeroVar(in.nextString());
                           renderer.variables.put(name, var);
                           renderer.variables.put("!" + name, new JsonHeroVar.Neg(var));
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("custom") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.effects = new HashMap<>();
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        name = in.nextName();
                        if (in.peek() == JsonToken.BEGIN_OBJECT) {
                           HeroEffectJson effect = HeroEffectJson.read(name, in);
                           if (effect != null) {
                              effect.json = renderer;
                              renderer.effects.put(effect.id, effect);
                           }
                        }
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("texture") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.texture = TextureGetter.read(in);
                  continue;
               }

               if (name.equals("lights") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.lights = TextureGetter.read(in);
                  continue;
               }

               if (name.equals("showModel") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.showModel = new boolean[BodyPart.values().length][SlotType.values().length];
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        BodyPart part = BodyPart.get(in.nextName());
                        if (part != null && in.peek() == JsonToken.BEGIN_ARRAY) {
                           for (SlotType slot : JsonHelper.readEnumSet(in, SlotType::valueOf)) {
                              renderer.showModel[part.ordinal()][slot.ordinal()] = true;
                           }
                           continue;
                        }
                     }

                     in.skipValue();
                  }

                  in.endObject();
                  continue;
               }

               if (name.equals("fixHatLayer") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  Set<SlotType> set = JsonHelper.readEnumSet(in, SlotType::valueOf);
                  renderer.fixHatLayer = new boolean[SlotType.values().length];

                  for (SlotType slot : set) {
                     renderer.fixHatLayer[slot.ordinal()] = true;
                  }
                  continue;
               }

               if (name.equals("itemIcons") && in.peek() == JsonToken.BEGIN_OBJECT) {
                  renderer.itemIcons = new String[SlotType.values().length];
                  in.beginObject();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.NAME) {
                        SlotType slot = null;
                        name = in.nextName();

                        try {
                           slot = SlotType.valueOf(name);
                        } catch (Exception e) {
                           throw new IOException("Invalid slot type: " + name);
                        }

                        if (slot != null && in.peek() == JsonToken.STRING) {
                           renderer.itemIcons[slot.ordinal()] = in.nextString();
                        }
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endObject();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return renderer;
      }
   }
}
