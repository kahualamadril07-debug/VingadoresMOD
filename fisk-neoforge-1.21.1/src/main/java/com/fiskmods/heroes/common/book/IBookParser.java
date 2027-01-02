package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.common.book.json.JsonBook;
import com.fiskmods.heroes.common.book.json.JsonChapter;
import com.fiskmods.heroes.common.book.json.JsonPage;
import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;

/** Port fiel de IBookParser (1.7.10): parser de livro JSON -> paginas.
 *  NOTA (1.21.1): FontRenderer vira Font (width/plainSubstrByWidth). */
public interface IBookParser {
   void parse(JsonBook var1, List<JsonChapter> var2, Book var3, Font var4);

   int getPageWidth();

   class Impl implements IBookParser {
      public static final List<IPageParser> PARSERS = Lists.newArrayList(new IPageParser[] {new IPageParser.Impl()});

      public Impl() {
      }

      @Override
      public void parse(JsonBook jsonBook, List<JsonChapter> jsonChapters, Book book, Font font) {
         JsonPage jsonTOC = null;
         List<Page> queuedPages = new ArrayList<>();
         List<Chapter> queuedSummaries = new ArrayList<>();

         for (JsonPage jsonPage : jsonBook.pages) {
            if (jsonPage.id.equals("toc")) {
               jsonTOC = jsonPage;
            } else {
               queuedPages.add(jsonPage.build(book));
            }
         }

         int chapterId = 0;

         for (JsonChapter jsonChapter : jsonChapters) {
            Chapter chapter = new Chapter(jsonChapter.name);
            chapter.pageId = "chapter" + chapterId++;
            queuedPages.add(chapter);

            label76:
            for (JsonPage jsonPage : jsonChapter.pages) {
               String id = jsonPage.id;
               if (id.startsWith("generated/")) {
                  id = id.substring("generated/".length());
                  if (id.equals("summary")) {
                     queuedSummaries.add(chapter);
                     continue;
                  }

                  for (IPageParser parser : PARSERS) {
                     if (parser.parseGenerated(id, queuedPages)) {
                        continue label76;
                     }
                  }
               }

               queuedPages.add(jsonPage.build(book));
            }
         }

         if (jsonTOC != null) {
            book.addPage(jsonTOC.build(book));
         }

         book.addAll(queuedPages);

         for (Chapter chapter : queuedSummaries) {
            book.addChapterSummary(chapter);
         }

         Page toc = book.getPageFromId("toc");
         if (toc != null) {
            for (Chapter chapter : book.chapters) {
               String title = chapter.text;
               String num = chapter.pageNumber + "";
               int cap = this.getPageWidth() - font.width(".") / 2;
               title = font.plainSubstrByWidth(title, cap - font.width(num + "..."));

               while (font.width(title + num) < cap) {
                  title = title + ".";
               }

               toc.text = toc.text + String.format("<link=%s?c=BLACK>%s</link>\n", chapter.pageId, title + num);
            }
         }
      }

      @Override
      public int getPageWidth() {
         return 116;
      }
   }
}
