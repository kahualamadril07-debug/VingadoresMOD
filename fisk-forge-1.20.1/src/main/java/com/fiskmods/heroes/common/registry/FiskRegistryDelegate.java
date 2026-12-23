package com.fiskmods.heroes.common.registry;

/**
 * Port fiel da interface RegistryDelegate (cpw.mods.fml 1.7.10).
 */
public interface FiskRegistryDelegate<T> {
   T get();

   String name();

   Class<T> type();

   /** Port fiel de RegistryDelegate.Delegate (1.7.10). */
   interface Delegate<T> extends FiskRegistryDelegate<T> {
   }
}
