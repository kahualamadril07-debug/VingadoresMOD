package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.hero.HeroIteration;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;

/** Port fiel de SHFormatHelper (1.7.10): formatação de números/heróis — lógica original integral. */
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

   // fiel: nome formatado do herói/iteração (lógica original integral)
   public static String formatHero(HeroIteration iter) {
      String s = iter.hero.getLocalizedName();
      List<String> args = new ArrayList<>();
      if (s.contains("/")) {
         args.add(s.substring(s.indexOf("/") + 1));
         s = s.substring(0, s.indexOf("/"));
      }

      if (iter.hero.getVersion() != null) {
         args.add(Component.translatable(iter.hero.getVersion()).getString());
      }

      if (iter.hasName()) {
         args.add(iter.getLocalizedIterName());
      }

      return s.trim();
   }

   // fiel: formatFileSize original (log10 em base 1024)
   public static String formatFileSize(long size) {
      if (size <= 0L) {
         return "0";
      }

      int digitGroups = (int)(Math.log10(size) / Math.log10(1024.0));
      return FILE_SIZE_FORMAT.format(size / Math.pow(1024.0, digitGroups)) + " " + FILE_SIZE_UNITS[digitGroups];
   }
}
