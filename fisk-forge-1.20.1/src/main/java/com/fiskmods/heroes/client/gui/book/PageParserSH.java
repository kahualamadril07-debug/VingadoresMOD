package com.fiskmods.heroes.client.gui.book;

import com.fiskmods.heroes.common.book.IPageParser;
import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.util.SHComparators;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public enum PageParserSH implements IPageParser {
   INSTANCE;

   PageParserSH() {
   }

   @Override
   public boolean parseGenerated(String id, List<Page> queue) {
      if (id.equals("registry_characters_all")) {
         Hero.REGISTRY.getValues().stream().filter(t -> !t.isHidden()).sorted(SHComparators.TIER).forEach(t -> {
            queue.add(new PageCharacter(t, false));
            queue.add(new PageCharacter(t, true));
         });
         return true;
      }

      if (id.equals("registry_powers_all")) {
         Set<Power> set = Hero.REGISTRY.getValues().stream().filter(t -> !t.isHidden()).flatMap(t -> t.getPowers().stream()).collect(Collectors.toSet());
         PowerRegistry.powers()
            .stream()
            .filter(set::contains)
            .sorted(Comparator.comparing(t -> t.getLocalizedName()))
            .forEach(t -> PagePower.addPages(t, queue));
      }

      return false;
   }
}
