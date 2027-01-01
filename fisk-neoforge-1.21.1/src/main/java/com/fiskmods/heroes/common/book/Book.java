package com.fiskmods.heroes.common.book;

import com.google.gson.JsonParseException;

/** Port minimo de Book (1.7.10): apenas BookParseException fiel.
 *  NOTA (1.21.1): o corpo de Book (parser/render do livro, GuiSuperheroesBook, texturas) e o lote
 *  GUI do livro — JsonPage.build e os initType de WidgetType esperam essa classe. */
public class Book {
   public static class BookParseException extends JsonParseException {
      public final String fileName;

      public BookParseException(JsonParseException cause, String parsingFile) {
         super(cause.getMessage(), cause);
         this.fileName = parsingFile;
      }
   }
}
