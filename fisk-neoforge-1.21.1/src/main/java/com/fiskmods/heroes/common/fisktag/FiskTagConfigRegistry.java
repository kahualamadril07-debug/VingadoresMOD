package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import java.util.Collection;
import java.util.Set;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;

/** Port fiel de FiskTagConfigRegistry (1.7.10): registro restaurável de configs FiskTag — lógica original integral. */
public enum FiskTagConfigRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagConfig> configs = new BackupMap<>();

   FiskTagConfigRegistry() {
   }

   public static FiskTagConfig get(String key) {
      return INSTANCE.configs.get(FiskHeroes.namespace(key));
   }

   public static Collection<FiskTagConfig> configs() {
      return INSTANCE.configs.values();
   }

   public static Set<String> keys() {
      return INSTANCE.configs.keySet();
   }

   public static int size() {
      return INSTANCE.configs.size();
   }

   @Override
   public void inject(ReloadContainer reload) {
      // NOTA (1.21.1): sem register() no placeholder; o original registra o nome da config aqui
      reload.fisktagConfigs.forEach((k, v) -> this.configs.put(k.toString(), v));
   }

   @Override
   public void reset() {
      this.configs.reset();
   }

   @Override
   public void restore() {
      this.configs.restore();
   }
}
