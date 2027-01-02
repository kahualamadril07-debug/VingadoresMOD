package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.common.book.json.JsonClickable;
import com.fiskmods.heroes.common.book.widget.Widget;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

/** Port fiel de Page (1.7.10): pagina do livro (dados).
 *  NOTA (1.21.1): StatCollector vira Component.translatable (mesma chave de lang). */
public class Page implements Comparable<Page> {
   protected final String[] header = new String[2];
   public String text;
   public Book parent;
   public String pageId = "";
   public int pageNumber;
   public List<JsonClickable> jsonClickables = new ArrayList<>();
   public List<Clickable> clickables = new ArrayList<>();
   public List<Widget> widgets = new ArrayList<>();

   public Page(String text, String... header) {
      this.text = text;
      if (header != null) {
         for (int i = 0; i < Math.min(header.length, 2); i++) {
            this.header[i] = header[i];
         }
      }
   }

   public Page() {
      this("");
   }

   public Page setPageId(String id) {
      this.pageId = id;
      return this;
   }

   public void addTo(Book book) {
      this.parent = book;
      this.pageNumber = book.getTotalPages();
      book.pages.add(this);
   }

   public String[] getHeader() {
      String[] astring = new String[this.header.length];

      for (int i = 0; i < astring.length; i++) {
         if (this.header[i] != null && !this.header[i].isEmpty()) {
            astring[i] = Component.translatable(this.header[i]).getString();
         }
      }

      return astring;
   }

   public String getSummaryTitle() {
      return this.getHeader()[0];
   }

   public int compareTo(Page o) {
      return this.getSummaryTitle().compareTo(o.getSummaryTitle());
   }
}
