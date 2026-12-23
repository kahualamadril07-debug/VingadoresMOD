package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.Conditionals;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJson;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableSet;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import net.minecraftforge.event.TickEvent.Phase;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class HeroEffectJson implements HeroRenderer.Pass {
   private static final HashBiMap<String, Class<? extends HeroEffectJson>> REGISTRY = HashBiMap.create();
   protected final Minecraft mc = Minecraft.getMinecraft();
   public final Conditionals conditionals = new Conditionals();
   public Set<SlotType> applicable;
   public String id;
   public HeroRendererJson renderer;
   public JsonHeroRenderer json;
   private int prevTexture = -1;

   public HeroEffectJson() {
   }

   public static void register(String key, Class<? extends HeroEffectJson> value) {
      REGISTRY.put(key, value);
   }

   public static Class<? extends HeroEffectJson> get(String key) {
      return (Class<? extends HeroEffectJson>)REGISTRY.get(key);
   }

   public static String getKey(Class<? extends HeroEffectJson> value) {
      return (String)REGISTRY.inverse().get(value);
   }

   public static ImmutableSet<String> getKeys() {
      return ImmutableSet.copyOf(REGISTRY.keySet());
   }

   public HeroEffectJson provideContext(HeroRendererJson heroRenderer) {
      this.renderer = heroRenderer;
      this.json = heroRenderer.json;
      heroRenderer.model.renderer = heroRenderer;
      return this;
   }

   public abstract boolean shouldRenderPass(ModelBipedMultiLayer var1, Entity var2, int var3);

   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
   }

   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
   }

   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
   }

   public abstract void read(JsonReader var1, String var2, JsonToken var3) throws IOException;

   public void init(JsonHeroRenderer json) {
      this.conditionals.init(json);
   }

   public void load(JsonHeroRenderer json, IResourceManager manager, TextureManager textureManager) throws IOException {
   }

   public void pushTexture() {
      this.prevTexture = GL11.glGetInteger(32873);
   }

   public void popTexture() {
      if (this.prevTexture != -1) {
         GL11.glBindTexture(3553, this.prevTexture);
      }
   }

   public void bindDefaultTexture(int pass) {
      this.renderer.bindDefaultTexture(pass);
   }

   public void bindTexture(Entity entity, ItemStack stack, String key, int pass) {
      if (pass == 4) {
         pass = 0;
      }

      if (HeroRenderer.Pass.isTexturePass(pass)) {
         if (key == null) {
            this.bindDefaultTexture(pass);
            return;
         }

         ResourceLocation location = this.json.getResource(entity, stack, key);
         if (location != null) {
            this.mc.getTextureManager().bindTexture(location);
         }
      }
   }

   public void bindTexture(Entity entity, int slot, String key, int pass) {
      if (entity instanceof LivingEntity) {
         this.bindTexture(entity, ((LivingEntity)entity).getEquipmentInSlot(4 - slot), key, pass);
      } else {
         this.bindTexture(entity, null, key, pass);
      }
   }

   public void bindTexture(Entity entity, ItemStack stack, MultiTexture key, int pass) {
      this.bindTexture(entity, stack, key.get(pass), pass);
   }

   public void bindTexture(Entity entity, int slot, MultiTexture key, int pass) {
      this.bindTexture(entity, slot, key.get(pass), pass);
   }

   public static HeroEffectJson read(String key, JsonReader in) throws IOException {
      String id = key;
      if (key.contains("|")) {
         key = key.split("\\|")[0];
      }

      Class<? extends HeroEffectJson> type = get(key);
      if (type == null) {
         in.skipValue();
         return null;
      }

      HeroEffectJson effect = null;

      try {
         effect = type.newInstance();
      } catch (Exception e) {
         throw new IOException(e);
      }

      effect.id = id;
      in.beginObject();
      String name = "";

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            name = in.nextName();
            if (name.equals("applicable") && in.peek() == JsonToken.BEGIN_ARRAY) {
               effect.applicable = JsonHelper.readEnumSet(in, SlotType::valueOf);
            } else if (name.equals("effectId") && in.peek() == JsonToken.STRING) {
               effect.id = effect.id + "|" + in.nextString();
            } else if (name.equals("conditionals")) {
               effect.conditionals.read(in);
            } else {
               effect.read(in, name, in.peek());
            }
         } else {
            in.skipValue();
         }
      }

      if (effect.applicable == null) {
         effect.applicable = new HashSet<>();
      }

      in.endObject();
      return effect;
   }
}
