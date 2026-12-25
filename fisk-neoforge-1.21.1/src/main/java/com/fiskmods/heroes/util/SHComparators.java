package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.hero.Hero;
import java.util.Comparator;
import java.util.function.Function;

/** Port fiel de SHComparators (1.7.10): comparadores originais (TIER/STRING_WITH_NUMBERS/fabricator). */
public class SHComparators {
   public static final Comparator<Hero> TIER = Comparator.comparing(Hero::getTier).thenComparing(Function.identity());
   public static final Comparator<String> STRING_WITH_NUMBERS = new Comparator<String>() {
      public int compare(String o1, String o2) {
         String s1 = o1.replaceAll("\\d", "");
         String s2 = o2.replaceAll("\\d", "");
         return s1.equalsIgnoreCase(s2) ? this.extractInt(o1) - this.extractInt(o2) : o1.compareTo(o2);
      }

      private int extractInt(String s) {
         String num = s.replaceAll("\\D", "");
         return num.isEmpty() ? 0 : Integer.parseInt(num);
      }
   };

   public SHComparators() {
   }

   public static Comparator<Hero> fabricator(int maxTier) {
      return (o1, o2) -> o1.getTier().tier <= maxTier && o2.getTier().tier <= maxTier ? o1.compareTo(o2) : TIER.compare(o1, o2);
   }
}
