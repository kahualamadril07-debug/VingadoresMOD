package com.fiskmods.heroes.common.predicate;

import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.hero.Hero;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de NodeSelector (1.7.10): busca de nos/herois por texto com @dominio — logica original integral. */
public class NodeSelector {
   public static final Pattern DOMAIN_PATTERN = Pattern.compile("(?<=^| )@(\\w+)(?=$| )");

   public NodeSelector() {
   }

   public static boolean matches(FabricatorNode node, String s) {
      if (s.isEmpty()) {
         return true;
      } else {
         s = s.trim().replaceAll(" {2,}", " ").toLowerCase(Locale.ROOT);
         if (node.getLocalizedName().toLowerCase(Locale.ROOT).contains(s)) {
            return true;
         } else {
            Hero hero;
            if ((hero = node.getSuit()) != null) {
               return matches(hero, s);
            } else if ((s = matchDomain(ResourceLocation.parse(node.getName()).getNamespace(), s)) == null) {
               return false;
            } else {
               return s.isEmpty() ? true : node.getLocalizedName().toLowerCase(Locale.ROOT).contains(s);
            }
         }
      }
   }

   public static boolean matches(Hero hero, String s) {
      if ((s = matchDomain(hero.getRegistryName().getNamespace(), s)) == null) {
         return false;
      } else if (s.isEmpty()) {
         return true;
      } else {
         return hero.getLocalizedName().toLowerCase(Locale.ROOT).contains(s)
            ? true
            : hero.getVersion() != null && Component.translatable(hero.getVersion()).getString().toLowerCase(Locale.ROOT).contains(s);
      }
   }

   public static String matchDomain(String domain, String s) {
      Matcher m = DOMAIN_PATTERN.matcher(s);
      if (m.find()) {
         String match = s.substring(m.start() + 1, m.end());
         if (!domain.toLowerCase(Locale.ROOT).startsWith(match)) {
            return null;
         }

         s = (s.substring(0, m.start()) + s.substring(m.end(), s.length())).trim().replaceAll(" {2,}", " ");
      }

      return s;
   }
}
