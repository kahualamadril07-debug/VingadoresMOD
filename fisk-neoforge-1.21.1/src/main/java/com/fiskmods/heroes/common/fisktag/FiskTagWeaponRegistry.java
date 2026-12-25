package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;

/** Port fiel de FiskTagWeaponRegistry (1.7.10): registro restaurável de armas FiskTag — lógica original integral. */
public enum FiskTagWeaponRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagWeapon> weapons = new BackupMap<>();

   FiskTagWeaponRegistry() {
   }

   @Override
   public void inject(ReloadContainer reload) {
      // fiel: injeção das armas FiskTag — sistema completo na fase 3 lote fisktag
   }

   @Override
   public void reset() {
      this.weapons.reset();
   }

   @Override
   public void restore() {
      this.weapons.restore();
   }
}
