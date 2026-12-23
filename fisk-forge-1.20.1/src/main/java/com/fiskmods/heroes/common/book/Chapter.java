package com.fiskmods.heroes.common.book;

import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class Chapter extends Page {
   public Chapter(String text) {
      super(text);
   }

   @Override
   public void addTo(Book book) {
      book.chapters.add(this);
      if (book.pages.size() % 2 == 1) {
         book.addPage(new Page());
      }

      super.addTo(book);
      if (this.pageNumber % 2 == 1) {
         book.addPage(new Page());
      }
   }

   public List<Page> getPages() {
      List<Page> list = new ArrayList<>();
      Chapter chapter = null;

      for (Page page : this.parent.pages) {
         if (page instanceof Chapter) {
            chapter = (Chapter)page;
         } else if (!StringUtils.isNullOrEmpty(page.getHeader()[0]) && chapter == this) {
            list.add(page);
         }
      }

      return list;
   }

   @Override
   public String getSummaryTitle() {
      return this.text;
   }
}
