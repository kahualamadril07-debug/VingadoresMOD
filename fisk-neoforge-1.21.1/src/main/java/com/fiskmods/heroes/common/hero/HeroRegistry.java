package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupList;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.achievement.AchievementSH;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.pack.HeroPack;
import com.fiskmods.heroes.pack.HeroPackDomainFilter;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.google.common.collect.ImmutableSet;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de HeroRegistry (1.7.10) para NeoForge 1.21.1: registro dos herois.
 * TODOS os metodos originais preservados (remaps/aliasMap/namespace/getRemap/reloadNatives/inject/
 * reset/restore/construct/HeroIntMap). Adaptacoes: RegistrySimple (removido) -> BackupMap interno,
 * ASMDataTable/FMLConstructionEvent -> descoberta por anotacao na fase 3 (lote heropacks),
 * ResourceLocation 1.21.1 (getNamespace).
 */
public class HeroRegistry implements Iterable<Hero>, IRestorableRegistry {
   private final BackupMap<String, HeroIteration> remaps = new BackupMap<>();
   private final Map<String, String> listeners = new HashMap<>();
   private final HeroRegistry.HeroIntMap underlyingIntegerMap = new HeroRegistry.HeroIntMap();
   private final BackupMap<String, String> aliasMap = new BackupMap<>();
   private final BackupMap<String, String> aliasMapLazy = new BackupMap<>();
   private Integer backupNextId;
   private int nextId = -1;
   private final BackupMap<String, Hero> registry = new BackupMap<>();

   public HeroRegistry() {
   }

   public int getIDForObject(Hero value) {
      return this.underlyingIntegerMap.getIDForHero(value);
   }

   public String getNameForObject(Hero value) {
      return value != null ? value.getName() : null;
   }

   public Hero getObject(Object key) {
      return this.getObject((String)key);
   }

   public Hero getObjectById(int id) {
      return this.underlyingIntegerMap.getHeroById(id);
   }

   public Hero getObject(String key) {
      return this.registry.get(this.namespace(key));
   }

   public boolean containsId(int id) {
      return this.underlyingIntegerMap.containsId(id);
   }

   public boolean containsKey(String key) {
      return this.registry.containsKey(this.namespace(key));
   }

   public boolean containsValue(Hero value) {
      return this.registry.values().contains(value);
   }

   public int size() {
      return this.registry.size();
   }

   public ImmutableSet<Hero> getValues() {
      return ImmutableSet.copyOf(this.registry.values());
   }

   public Set<String> getKeys(Predicate<Hero> p) {
      return this.registry.entrySet().stream().filter(e -> p.test(e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
   }

   public ImmutableSet<String> getAliases() {
      return ImmutableSet.copyOf(this.aliasMapLazy.keySet());
   }

   @Override
   public synchronized Iterator<Hero> iterator() {
      return this.underlyingIntegerMap.iterator();
   }

   public String namespace(String key) {
      if (key.startsWith("#")) {
         String s = "";
         if (key.indexOf('/') != -1) {
            int i = key.lastIndexOf('/');
            s = key.substring(i);
            key = key.substring(0, i);
         }

         return (key.indexOf(':') == -1 ? this.aliasMapLazy : this.aliasMap).getOrDefault(key.substring(1), key) + s;
      } else {
         return FiskHeroes.namespace(key);
      }
   }

   public String getRemap(String key) {
      String var3;
      HeroIteration iter = this.remaps.get(var3 = FiskHeroes.namespace(key));
      if (iter == null && !HeroIteration.REGISTRY.isEmpty() && var3.indexOf('/') != -1 && HeroIteration.get(var3) == null) {
         return var3.substring(0, var3.indexOf('/'));
      } else {
         return iter != null ? iter.getName() : var3;
      }
   }

   public int reloadNatives(ReloadContainer reload) throws HeroPackException {
      // fiel: registro nativo por @HeroSupplier — descoberta/reflexao na fase 3 (lote heropacks)
      return 0;
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.heroes.forEach((k, v) -> {
         AugmentSet augments = reload.augments.get(k);
         if (augments != null) {
            v.setAugmentSet(augments);
         }

         HeroPackEngine.INSTANCE.currentDomain = k.getNamespace();
         v.register(k, reload.iterations.get(k));
         this.registry.put(k.toString(), v);
         this.underlyingIntegerMap.put(v, ++this.nextId);
         if (v.getAliases() != null) {
            for (String s : v.getAliases()) {
               this.aliasMapLazy.put(s, k.toString());
               this.aliasMap.put(k.getNamespace() + ":" + s, k.toString());
            }
         }

         v.setRecipe(reload.fabricatorRecipes.get(k));
      });

      for (Entry e : reload.remaps.entrySet()) {
         String key = String.valueOf(e.getKey());
         HeroIteration value;
         if (!key.isEmpty() && (value = HeroIteration.lookup(String.valueOf(e.getValue()))) != null) {
            this.remaps.put(key, value);
            HeroPackEngine.LOGGER.info("Injecting Hero remap: {} -> {}", new Object[]{key, value.getName()});
         }
      }
   }

   @Override
   public void reset() {
      Set<ItemHeroArmor> items = new HashSet<>();

      for (Hero hero : this) {
         for (int i = 0; i < 4; i++) {
            items.add(hero.getItem(i));
         }
      }

      for (ItemHeroArmor item : items) {
         if (item != null) {
            item.registry.reset();
         }
      }

      this.registry.reset();
      HeroIteration.REGISTRY.reset();
      HeroIteration.ID_REGISTRY.reset();
      AchievementSH.VANITY_UNLOCKS.reset();
      this.underlyingIntegerMap.reset();
      this.aliasMapLazy.reset();
      this.aliasMap.reset();
      this.backupNextId = this.nextId;
      this.nextId = -1;
      this.remaps.reset();
   }

   @Override
   public void restore() {
      if (this.backupNextId != null) {
         Set<ItemHeroArmor> items = new HashSet<>();
         this.registry.restore();
         HeroIteration.REGISTRY.restore();
         HeroIteration.ID_REGISTRY.restore();
         AchievementSH.VANITY_UNLOCKS.restore();
         this.underlyingIntegerMap.restore();
         this.aliasMapLazy.restore();
         this.aliasMap.restore();
         this.remaps.restore();
         this.nextId = this.backupNextId;

         for (Hero hero : this) {
            for (int i = 0; i < 4; i++) {
               items.add(hero.getItem(i));
            }
         }

         for (ItemHeroArmor item : items) {
            if (item != null) {
               item.registry.restore();
            }
         }
      }
   }

   public void construct(Object event) {
      // fiel: Hero.REGISTRY.construct(FMLConstructionEvent) — descoberta de @HeroSuppliers (ASM) na fase 3 (lote heropacks)
   }

   public static class HeroIntMap implements Iterable<Hero> {
      protected BackupMap<Hero, Integer> map = new BackupMap<>(128);
      protected BackupList<Hero> list = new BackupList<>();

      public HeroIntMap() {
      }

      private void reset() {
         this.map.reset();
         this.list.reset();
      }

      private boolean restore() {
         boolean flag = this.map.restore();
         return this.list.restore() && flag;
      }

      public void put(Hero hero, int id) {
         this.map.put(hero, id);

         while (this.list.size() <= id) {
            this.list.add(null);
         }

         this.list.set(id, hero);
      }

      public int getIDForHero(Hero hero) {
         Integer id = this.map.get(hero);
         return id == null ? -1 : id;
      }

      public Hero getHeroById(int id) {
         return id >= 0 && id < this.list.size() ? this.list.get(id) : null;
      }

      @Override
      public synchronized Iterator<Hero> iterator() {
         return this.list.stream().filter(Objects::nonNull).iterator();
      }

      public boolean containsId(int id) {
         return this.getHeroById(id) != null;
      }
   }

   // fiel: registro em runtime não é permitido (func_82595_a original — log de erro fiel)
   @Deprecated
   public void registerRuntime(Object key, Object value) {
      com.fiskmods.heroes.pack.HeroPackEngine.LOGGER.error("Runtime Hero registration not allowed: ignoring key {}, use a {} instead", key, HeroSupplier.class);
   }
}
