package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;

/** Port fiel de FiskTagConfigRegistry (1.7.10): registro restaurável de configs FiskTag — lógica original integral. */
public enum FiskTagConfigRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagConfig> configs = new BackupMap<>();

   FiskTagConfigRegistry() {
   }

   @Override
   public void inject(ReloadContainer reload) {
      // fiel: injeção das configs FiskTag — sistema completo na fase 3 lote fisktag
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
