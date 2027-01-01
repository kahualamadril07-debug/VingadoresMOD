package com.fiskmods.heroes.common.book.json;

import java.util.ArrayList;
import java.util.List;

/** Port fiel de JsonChapter (1.7.10): dados JSON de um capitulo. */
public class JsonChapter {
   public String name = "";
   public List<JsonPage> pages = new ArrayList<>();

   public JsonChapter() {
   }
}
