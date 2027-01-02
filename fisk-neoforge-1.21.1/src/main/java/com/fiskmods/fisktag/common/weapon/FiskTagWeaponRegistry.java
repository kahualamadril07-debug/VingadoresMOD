package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;

/** Port fiel de FiskTagWeaponRegistry (1.7.10). */
public enum FiskTagWeaponRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FiskTagWeapon> registry = new BackupMap<>();

   FiskTagWeaponRegistry() {
   }

   public static FiskTagWeapon get(String key) {
      return INSTANCE.registry.get(FiskHeroes.namespace(key));
   }

   public static Collection<FiskTagWeapon> weapons() {
      return INSTANCE.registry.values();
   }

   public static int size() {
      return INSTANCE.registry.size();
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.fisktagWeapons.forEach((k, v) -> {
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
