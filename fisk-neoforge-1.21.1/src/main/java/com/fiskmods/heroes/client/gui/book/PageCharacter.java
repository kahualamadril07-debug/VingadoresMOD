package com.fiskmods.heroes.client.gui.book;

import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.client.resources.language.I18n;

/** Port fiel de PageCharacter (1.7.10): pagina do livro com preview/stats do heroi. */
public class PageCharacter extends Page {
   public final Hero hero;
   public final boolean stats;

   public PageCharacter(Hero hero, boolean stats) {
      this.hero = hero;
      this.stats = stats;
      this.setPageId(hero.getUnlocalizedName());
   }

   @Override
   public String[] getHeader() {
      return this.stats ? this.header : this.hero.getHeaderText();
   }

   @Override
   public String getSummaryTitle() {
      String name = this.hero.getLocalizedName();
      if (this.hero.getVersion() != null) {
         name = String.format("%s (%s)", name, I18n.get(this.hero.getVersion()));
      }

      return name;
   }
}
