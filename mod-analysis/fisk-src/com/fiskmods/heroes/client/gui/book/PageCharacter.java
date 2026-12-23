package com.fiskmods.heroes.client.gui.book;

import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.hero.Hero;
import net.minecraft.client.resources.I18n;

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
         name = String.format("%s (%s)", name, I18n.func_135052_a(this.hero.getVersion(), new Object[0]));
      }

      return name;
   }
}
