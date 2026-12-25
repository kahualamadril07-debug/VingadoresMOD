package com.fiskmods.heroes.pack;

/**
 * Port fiel de IRestorableRegistry (1.7.10): registros restauraveis no reload de hero packs.
 * inject/reset/restore — comportamento completo na fase 3 (lote heropacks).
 */
public interface IRestorableRegistry {
   void inject(ReloadContainer reload);

   void reset();

   void restore();
}
