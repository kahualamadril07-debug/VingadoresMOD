package com.fiskmods.heroes.util;

/** Port fiel do SHFormatHelper (1.7.10) para 1.20.1. */

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SHFormatHelper {
   private static final DecimalFormat FILE_SIZE_FORMAT = new DecimalFormat("#,##0.#");
   private static final String[] FILE_SIZE_UNITS = new String[]{"B", "kB", "MB", "GB", "TB"};

   public SHFormatHelper() {
   }

   public static String formatNumber(double n) {
      return String.format(Locale.ROOT, "%,f", n);
   }

   public static String formatNumber(int n) {
      return String.format(Locale.ROOT, "%,d", n);
   }

   // PORT-PENDENTE(fase 5): formatHero(HeroIteration) — entra com o sistema de herois

   public static String formatFileSize(long size) {
      if (size <= 0L) {
         return "0";
      }

      int digitGroups = (int)(Math.log10(size) / Math.log10(1024.0));
      return FILE_SIZE_FORMAT.format(size / Math.pow(1024.0, digitGroups)) + " " + FILE_SIZE_UNITS[digitGroups];
   }
}
