package com.fiskmods.fisktag.common.configuration;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;
import java.util.Set;

/** Port fiel de FiskTagConfigRegistry (1.7.10). */
public enum FiskTagConfigRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagConfig> registry = new BackupMap<>();

   FiskTagConfigRegistry() {
   }

   public static FiskTagConfig get(String key) {
      return INSTANCE.registry.get(FiskHeroes.namespace(key));
   }

   public static Collection<FiskTagConfig> configs() {
      return INSTANCE.registry.values();
   }

   public static Set<String> keys() {
      return INSTANCE.registry.keySet();
   }

   public static int size() {
      return INSTANCE.registry.size();
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.fisktagConfigs.forEach((k, v) -> {
         v.register(k);
         this.registry.put(k.toString(), v);
      });
   }

   @Override
   public void reset() {
      this.registry.reset();
   }

   @Override
   public void restore() {
      this.registry.restore();
   }
}
