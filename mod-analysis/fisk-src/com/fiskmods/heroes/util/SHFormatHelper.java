package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.hero.HeroIteration;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.util.StatCollector;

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

   public static String formatHero(HeroIteration iter) {
      String s = iter.hero.getLocalizedName();
      List<String> args = new ArrayList<>();
      if (s.contains("/")) {
         args.add(s.substring(s.indexOf("/") + 1));
         s = s.substring(0, s.indexOf("/"));
      }

      if (iter.hero.getVersion() != null) {
         args.add(StatCollector.func_74838_a(iter.hero.getVersion()));
      }

      if (iter.hasName()) {
         args.add(iter.getLocalizedIterName());
      }

      if (!args.isEmpty()) {
         String s1 = "";

         for (int i = 0; i < args.size(); i++) {
            s1 = s1 + args.get(i);
            if (i < args.size() - 1) {
               s1 = s1 + ", ";
            }
         }

         s = String.format("%s (%s)", s, s1);
      }

      return s;
   }

   public static String formatFileSize(long size) {
      if (size <= 0L) {
         return "0";
      }

      int digitGroups = (int)(Math.log10(size) / Math.log10(1024.0));
      return FILE_SIZE_FORMAT.format(size / Math.pow(1024.0, digitGroups)) + " " + FILE_SIZE_UNITS[digitGroups];
   }
}
