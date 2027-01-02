package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import java.util.Collection;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;

/** Port fiel de FiskTagWeaponRegistry (1.7.10): registro restaurável de armas FiskTag — lógica original integral (tipo placeholder ate o lote do sistema de armas). */
public enum FiskTagWeaponRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagWeapon> weapons = new BackupMap<>();

   FiskTagWeaponRegistry() {
   }

   public static FiskTagWeapon get(String key) {
      return INSTANCE.weapons.get(FiskHeroes.namespace(key));
   }

   public static Collection<FiskTagWeapon> weapons() {
      return INSTANCE.weapons.values();
   }

   public static int size() {
      return INSTANCE.weapons.size();
   }

   @Override
   public void inject(ReloadContainer reload) {
      // NOTA (1.21.1): sem register() no placeholder; o original registra o nome da arma aqui
      reload.fisktagWeapons.forEach((k, v) -> this.weapons.put(k.toString(), v));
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
