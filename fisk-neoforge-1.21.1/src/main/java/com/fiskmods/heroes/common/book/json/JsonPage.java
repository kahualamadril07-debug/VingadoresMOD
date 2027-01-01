package com.fiskmods.heroes.common.book.json;

import com.fiskmods.heroes.common.book.widget.Widget;
import java.util.ArrayList;
import java.util.List;

/** Port fiel de JsonPage (1.7.10): dados JSON de uma pagina.
 *  NOTA (1.21.1): build(Book)->Page adiado com a GUI do livro (Book/Page nao portados). */
public class JsonPage {
   public String id = "";
   public String header = "";
   public String text = "";
   public List<Widget> extra = new ArrayList<>();
   public List<JsonClickable> clickables = new ArrayList<>();

   public JsonPage() {
   }
}
