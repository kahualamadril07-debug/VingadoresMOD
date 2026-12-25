package com.fiskmods.heroes.pack;

/** Port fiel de PackReference (1.7.10): referencia a um hero pack carregado (dominio/versao). */
public class PackReference {
   public final HeroPack pack;

   public PackReference(HeroPack pack) {
      this.pack = pack;
   }
}
