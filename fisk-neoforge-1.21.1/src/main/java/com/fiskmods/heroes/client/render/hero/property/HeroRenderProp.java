// Port fiel do original 1.7.10 (Fases 4/F6b/F6d): propriedade de render de heroi —
// registro por chave, predicado de ativacao, ciclo init/load/tick.
// NOTA (1.21.1): Phase e o enum local do lote js/hero.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.js.hero.InitializableResource;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.google.common.collect.HashBiMap;
import java.io.IOException;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public abstract class HeroRenderProp extends InitializableResource implements HeroRenderer.Pass {
   private static final HashBiMap<String, Class<? extends HeroRenderProp>> REGISTRY = HashBiMap.create();
   Predicate<Entity> predicate;

   public HeroRenderProp() {
   }

   public static void register(String key, Class<? extends HeroRenderProp> value) {
      REGISTRY.put(key, value);
   }

   public static Class<? extends HeroRenderProp> get(String key) {
      return REGISTRY.get(key);
   }

   public static String getKey(Class<? extends HeroRenderProp> value) {
      return REGISTRY.inverse().get(value);
   }

   public static HeroRenderProp create(String key) {
      try {
         return get(key).getDeclaredConstructor().newInstance();
      } catch (NullPointerException | ReflectiveOperationException e) {
         throw new RuntimeException(String.format("Unknown hero render property '%s'", key), e);
      }
   }

   public static HashBiMap<String, Class<? extends HeroRenderProp>> getRegistry() {
      return REGISTRY;
   }

   @Accessor.ParamType("function(JSEntity): returns Boolean")
   @Accessor.ParamNames("func")
   @Accessor.Desc("Sets the condition under which this property is enabled. By default, the condition is always true.")
   public HeroRenderProp setCondition(Function<JSEntity, Boolean> func) {
      this.predicate = t -> func.apply(JSEntity.wrap(t));
      return this;
   }

   protected final boolean isActive(Entity entity) {
      return this.predicate == null || this.predicate.test(entity);
   }

   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
   }

   @Override
   protected void load(ResourceManager manager) throws IOException {
   }

   public static <T extends HeroRenderProp, V> V get(HeroIteration iter, Entity entity, Class<T> c, Function<T, V> func, V defValue) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         T effect = renderer.getProp(c, entity);
         if (effect != null) {
            return func.apply(effect);
         }
      }

      return defValue;
   }

   public static <T extends HeroRenderProp, V> V get(
      HeroIteration iter, Entity entity, Class<T> c, java.util.function.BiFunction<HeroRenderer, T, V> func, V defValue
   ) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         T effect = renderer.getProp(c, entity);
         if (effect != null) {
            return func.apply(renderer, effect);
         }
      }

      return defValue;
   }

   public static <T extends HeroRenderProp> Integer getHex(HeroIteration iter, Entity entity, Class<T> c, Function<T, CachedColor> func, Integer defValue) {
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         T effect = renderer.getProp(c, entity);
         if (effect != null) {
            CachedColor color = func.apply(effect);
            return color.isNull() ? defValue : color.getHex();
         }
      }

      return defValue;
   }
}
