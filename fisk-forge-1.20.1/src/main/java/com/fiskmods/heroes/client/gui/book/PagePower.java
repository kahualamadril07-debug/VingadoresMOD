package com.fiskmods.heroes.client.gui.book;

import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.Power;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.StringJoiner;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PagePower extends Page {
   public final Power power;
   private final List<Page> pages;

   private PagePower(Power power, List<Page> pages) {
      super("", power.getUnlocalizedName());
      this.power = power;
      this.pages = pages;
      this.setPageId(power.getUnlocalizedName());
   }

   @Override
   public void addTo(Book book) {
      if (book.pages.size() % 2 == 1 && this.pages.size() > 1) {
         book.addPage(new Page());
      }

      super.addTo(book);
   }

   public static void addPages(Power power, List<Page> queue) {
      StringJoiner j = new StringJoiner("\n");
      power.entries()
         .stream()
         .sorted(Comparator.comparing(t -> t.modifier.getLocalizedName()))
         .forEach(
            e -> {
               j.add(
                  "\t"
                     + EnumChatFormatting.DARK_AQUA
                     + String.format("* <link=%s?c=%s>%s</link>", e.modifier.getUnlocalizedName(), "DARK_AQUA", e.modifier.getLocalizedName())
               );
               String sx = e.modifier.format(e, "   ");
               if (sx != null) {
                  j.add(sx);
               }
            }
         );
      LinkedList<Page> pages = new LinkedList<>();
      addStats(power, pages, Arrays.asList(j.toString().split("\t")), true);
      StringJoiner j1 = new StringJoiner("\n");
      Hero.REGISTRY.getValues().stream().filter(t -> !t.isHidden() && t.getPowers().contains(power)).sorted().forEach(hero -> {
         String sx = hero.getLocalizedName();
         if (hero.getVersion() != null) {
            sx = String.format("%s (%s)", sx, I18n.format(hero.getVersion(), new Object[0]));
         }

         j1.add(String.format("* <link=%s?c=BLACK>%s</link>", hero.getUnlocalizedName(), sx));
      });
      String s = j1.toString();
      if (pages.getLast().text.split("\n").length + s.split("\n").length + 2 <= (pages.size() == 1 ? 12 : 14)) {
         StringBuilder var10000 = new StringBuilder();
         Page var10002 = pages.getLast();
         var10002.text = var10000.append(var10002.text)
            .append("\n\n&l")
            .append(Language.translateToLocal("gui.metahuman_log.hero.users").trim())
            .append("&r\n")
            .append(s)
            .toString();
      } else {
         List<String> list = new ArrayList<>(Arrays.asList(s.split("\n")));
         Page page = null;

         for (boolean first = true; list.size() > 0; first = false) {
            if (page == null) {
               pages.add(page = new Page());
            }

            int limit = 14;
            if (first) {
               limit = 12;
               page.text = "&l" + Language.translateToLocal("gui.metahuman_log.hero.users").trim() + "&r";
            }

            while (list.size() > 0) {
               page.text = page.text + "\n" + list.remove(0);
               if (page.text.split("\n").length - 1 > limit) {
                  page = null;
                  break;
               }
            }
         }
      }

      queue.addAll(pages);
   }

   private static void addStats(Power power, List<Page> pages, List<String> sections, boolean first) {
      Page stats = first ? new PagePower(power, pages) : new Page();
      int limit = first ? 12 : 14;

      for (int i = 0; i < sections.size(); i++) {
         String section = sections.get(i);
         stats.text = stats.text + section;
         if (i > 0 && stats.text.split("\n").length > limit) {
            stats.text = stats.text.substring(0, stats.text.length() - section.length());
            pages.add(stats);
            addStats(power, pages, sections.subList(i, sections.size()), false);
            return;
         }
      }

      pages.add(stats);
   }
}
