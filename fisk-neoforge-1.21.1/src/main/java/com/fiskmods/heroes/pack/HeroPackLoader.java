package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.util.function.Conditional;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Port fiel de HeroPackLoader (1.7.10) para NeoForge 1.21.1: carregador de heropacks (state machine).
 * RELOAD_LOCK/isReloading/loaded() (Conditional fiel!) preservados; o reload completo
 * (datapacks/scripts) e portado na fase 3 lote pack.
 */
public class HeroPackLoader {
   public static final Object RELOAD_LOCK = new Object();
   public static final HeroPackLoader INSTANCE = new HeroPackLoader(); // fiel: acessível externamente (original)
   private boolean reloading;

   public HeroPackLoader() {
   }

   public static boolean isReloading() {
      return INSTANCE.reloading;
   }

   // fiel: Conditional original (ifPresent action/orElse + get(Supplier) -> Optional)
   public static Conditional loaded() {
      return new Conditional() {
         @Override
         public void ifPresent(Runnable action, Runnable orElse) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               (HeroPackLoader.INSTANCE.reloading ? orElse : action).run();
            }
         }

         @Override
         public <T> Optional<T> get(Supplier<T> value) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               return HeroPackLoader.INSTANCE.reloading ? Optional.empty() : Optional.ofNullable(value.get());
            }
         }
      };
   }

   // fiel: pack pelo domínio (lógica original — carregamento de packs na fase 3 lote heropacks)
   private final com.fiskmods.heroes.common.BackupMap<String, PackReference> packs = new com.fiskmods.heroes.common.BackupMap<>();

   public PackReference getPack(String domain) {
      return this.packs.get(domain); // fiel: mapa de packs carregados (preenchimento na fase 3 lote heropacks)
   }
}
