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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.ModContainer;
import com.fiskmods.heroes.common.compat.ASMDataTable.ASMData;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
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
import com.fiskmods.heroes.common.registry.SimpleRegistryBase;
import net.minecraft.resources.ResourceLocation;
import org.objectweb.asm.Type;

public class HeroRegistry extends RegistrySimple implements Iterable<Hero>, IRestorableRegistry {
   private final BackupMap<String, HeroIteration> remaps = new BackupMap<>();
   private final Map<String, String> listeners = new HashMap<>();
   private final HeroRegistry.HeroIntMap underlyingIntegerMap = new HeroRegistry.HeroIntMap();
   private final BackupMap<String, String> aliasMap = new BackupMap<>();
   private final BackupMap<String, String> aliasMapLazy = new BackupMap<>();
   private Integer backupNextId;
   private int nextId = -1;

   public HeroRegistry() {
   }

   protected Map createUnderlyingMap() {
      return new BackupMap();
   }

   @Deprecated
   public void putObject(Object key, Object value) {
      HeroPackEngine.LOGGER.error("Runtime Hero registration not allowed: ignoring key {}, use a {} instead", new Object[]{key, HeroSupplier.class});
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
      return (Hero)super.getObject(this.namespace(key));
   }

   public boolean containsId(int id) {
      return this.underlyingIntegerMap.containsId(id);
   }

   public boolean containsKey(String key) {
      return super.containsKey(this.namespace(key));
   }

   public boolean containsKey(Object key) {
      return this.containsKey((String)key);
   }

   public boolean containsValue(Hero value) {
      return this.registryObjects.values().contains(value);
   }

   public Set<String> getKeys() {
      return super.getKeys();
   }

   public int size() {
      return this.registryObjects.size();
   }

   public ImmutableSet<Hero> getValues() {
      return ImmutableSet.copyOf(this.registryObjects.values());
   }

   public Set<String> getKeys(Predicate<Hero> p) {
      return this.registryObjects.entrySet().stream().filter(e -> p.test((Hero)e.getValue())).map(Entry::getKey).collect(Collectors.toSet());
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
         if (key.indexOf(47) != -1) {
            int i = key.lastIndexOf(47);
            s = key.substring(i, key.length());
            key = key.substring(0, i);
         }

         return (key.indexOf(58) == -1 ? this.aliasMapLazy : this.aliasMap).getOrDefault(key.substring(1), key) + s;
      } else {
         return FiskHeroes.namespace(key);
      }
   }

   public String getRemap(String key) {
      String var3;
      HeroIteration iter = this.remaps.get(var3 = FiskHeroes.namespace(key));
      if (iter == null && !HeroIteration.REGISTRY.isEmpty() && var3.indexOf(47) != -1 && HeroIteration.get(var3) == null) {
         return var3.substring(0, var3.indexOf(47));
      } else {
         return iter != null ? iter.getName() : var3;
      }
   }

   public int reloadNatives(ReloadContainer reload) throws HeroPackException {
      String domain = null;
      int packCount = 0;

      try {
         Comparator<Entry<String, String>> c = Comparator.comparing(t -> "fiskheroes".equals(t.getKey()));

         for (Entry<String, String> e : this.listeners.entrySet().stream().sorted(c.reversed()).collect(Collectors.toList())) {
            domain = e.getKey();
            ModContainer container = (ModContainer)Loader.instance().getIndexedModList().get(domain);
            if (container != null) {
               Class<?> mainClass = Class.forName(e.getValue());
               HeroSupplier supplier = mainClass.getAnnotation(HeroSupplier.class);
               Constructor<? extends HeroPack> constr = supplier.packClass().getConstructor(File.class, boolean.class, HeroPackDomainFilter.class);
               HeroPack pack = constr.newInstance(container.getSource(), false, HeroPackDomainFilter.filterAllOrIgnore(domain));
               pack.reload(null, reload);
               if (pack.getHeroes() == null) {
                  throw new IllegalStateException("HeroSuppliers must specify at least one hero!");
               }

               for (Field field : mainClass.getFields()) {
                  if (field.getType() == Hero.class) {
                     ResourceLocation key = new ResourceLocation(domain, field.getName());
                     Hero hero;
                     if ((hero = pack.getHeroes().get(key)) != null) {
                        field.set(null, hero);
                        reload.heroes.put(key, hero);
                     }
                  }
               }

               reload.inject(pack);
               packCount++;
            }
         }

         return packCount;
      } catch (Exception e) {
         throw new HeroPackException(String.format("Failed to register native heroes for domain %s", domain), e);
      }
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.heroes.forEach((k, v) -> {
         AugmentSet augments = reload.augments.get(k);
         if (augments != null) {
            v.setAugmentSet(augments);
         }

         HeroPackEngine.INSTANCE.currentDomain = k.getResourceDomain();
         v.register(k, reload.iterations.get(k));
         this.registryObjects.put(k.toString(), v);
         this.underlyingIntegerMap.put(v, ++this.nextId);
         if (v.getAliases() != null) {
            for (String s : v.getAliases()) {
               this.aliasMapLazy.put(s, k.toString());
               this.aliasMap.put(k.getResourceDomain() + ":" + s, k.toString());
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

      ((BackupMap)this.registryObjects).reset();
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
         ((BackupMap)this.registryObjects).restore();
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

   public void construct(FMLConstructionEvent event) {
      for (ASMData data : event.getASMHarvestedData().getAll(HeroSupplier.class.getCanonicalName())) {
         String modid = (String)data.getAnnotationInfo().get("value");
         Type packClass = (Type)data.getAnnotationInfo().get("packClass");
         if (modid != null) {
            try {
               Class<?> main = Class.forName(data.getClassName());
               this.listeners.put(modid, data.getClassName());
            } catch (Exception e) {
               throw new RuntimeException(String.format("Failed to register HeroSupplier %s:", data.getClassName()), e);
            }
         }
      }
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
}
