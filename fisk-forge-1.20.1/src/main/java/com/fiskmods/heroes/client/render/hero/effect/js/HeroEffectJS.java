package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.common.collect.HashBiMap;
import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;

public abstract class HeroEffectJS extends InitializableResource {
   private static final HashBiMap<String, Class<? extends HeroEffectJS>> REGISTRY = HashBiMap.create();
   protected HeroRendererJS renderer;
   protected boolean rendered;

   public HeroEffectJS() {
   }

   public static void register(String key, Class<? extends HeroEffectJS> value) {
      REGISTRY.put(key, value);
   }

   public static Class<? extends HeroEffectJS> get(String key) {
      return (Class<? extends HeroEffectJS>)REGISTRY.get(key);
   }

   public static String getKey(Class<? extends HeroEffectJS> value) {
      return (String)REGISTRY.inverse().get(value);
   }

   public static HashBiMap<String, Class<? extends HeroEffectJS>> getRegistry() {
      return REGISTRY;
   }

   public static HeroEffectJS create(String key) {
      try {
         return get(key).newInstance();
      } catch (NullPointerException | InstantiationException | IllegalAccessException e) {
         throw new IllegalArgumentException(String.format("Unknown hero effect '%s'", key), e);
      }
   }

   HeroEffectJS contextualize(HeroRendererJS r) {
      this.renderer = r;
      this.rendered = false;
      return this;
   }

   @Accessor.Desc(
      "Renders this effect in its current state. render() may be invoked multiple times in a single frame to render this effect multiple times, often with different properties.\n\nONLY invoke during the render() phase!"
   )
   public void render() {
      if (this.renderer != null) {
         this.renderer.commitEffect(this.createRenderer(), this.shouldRenderLast());
         this.rendered = true;
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
   }

   protected boolean shouldRenderLast() {
      return false;
   }

   protected abstract HeroEffectRenderer createRenderer();
}
