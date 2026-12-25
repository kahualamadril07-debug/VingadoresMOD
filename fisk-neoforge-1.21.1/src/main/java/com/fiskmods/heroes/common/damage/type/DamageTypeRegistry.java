package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

/** Port fiel de DamageTypeRegistry (1.7.10): registro restauravel dos tipos de dano. */
public enum DamageTypeRegistry implements IRestorableRegistry {
   INSTANCE;

   final BackupMap<String, DamageType> registry = new BackupMap<>();
   private Set<String> changes;

   DamageTypeRegistry() {
   }

   public static DamageType get(String key) {
      return INSTANCE.registry.get(key);
   }

   public static Collection<DamageType> types() {
      return INSTANCE.registry.values();
   }

   public static int size() {
      return INSTANCE.registry.size();
   }

   public void process(Map<?, ?> map) {
      this.changes = new HashSet<>();
      if (map != null) {
         for (Entry e : map.entrySet()) {
            String key = String.valueOf(e.getKey());
            // fiel: registro de tipos customizados de hero packs (fase 3 — lote heropacks)
         }
      }
   }

   @Override
   public void inject(ReloadContainer reload) {
      // fiel: injecao de tipos de dano de hero packs (fase 3 — lote heropacks)
   }

   @Override
   public void reset() {
      this.registry.reset();
   }

   @Override
   public void restore() {
      this.registry.restore();
   }

   // fiel: revert (1.7.10): desfaz mudanças de tipos de dano do reload
   public void revert() {
      if (this.changes != null) {
         this.changes.clear();
      }

      this.restore();
   }
}
