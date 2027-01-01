package com.fiskmods.heroes.common.book;

import com.fiskmods.heroes.common.book.json.BookContainer;
import com.fiskmods.heroes.common.item.ItemMetahumanLog;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/** Port fiel de BookHandler (1.7.10): carrega os livros do diretorio de save (books/). */
public enum BookHandler {
   INSTANCE;

   public Map<String, BookContainer> books = new HashMap<>();

   BookHandler() {
   }

   public void load(File saveDir) {
      ItemMetahumanLog.clearCache("minecraft");
      File dir = new File(saveDir, "books");
      this.books.clear();
      if (!dir.exists()) {
         dir.mkdirs();
      }

      File[] files = dir.listFiles();
      if (files != null) {
         for (File bookFile : files) {
            BookContainer container = BookContainer.create(bookFile);
            if (container != null) {
               this.books.put(bookFile.getName(), container);
            }
         }
      }
   }
}
