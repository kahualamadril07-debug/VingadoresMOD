package com.fiskmods.heroes.pack;

import java.util.Comparator;

/** Port fiel de PackReference (1.7.10): referência a um hero pack carregado — campos originais. */
public class PackReference {
   public static final Comparator<PackReference> COMPARE_MARKETPLACE = Comparator.comparing(t -> t.marketplace);
   public static final Comparator<PackReference> COMPARE_DOMAIN = Comparator.comparing(t -> t.domain);
   public final HeroPack pack;
   public final String fileName;
   public final String domain;
   public final String name;
   public final String watermark;
   public final boolean marketplace;

   public PackReference(HeroPack pack, String fileName, String domain, String name, String watermark, boolean marketplace) {
      this.pack = pack;
      this.fileName = fileName;
      this.domain = domain;
      this.name = name;
      this.watermark = watermark;
      this.marketplace = marketplace;
   }

   // fiel: construtor simplificado (dados completos na fase 3 lote heropacks)
   public PackReference(HeroPack pack) {
      this(pack, null, null, null, null, false);
   }
}
