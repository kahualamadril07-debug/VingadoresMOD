package com.fiskmods.heroes.common.book.json;

import com.fiskmods.heroes.common.book.Book;
import com.fiskmods.heroes.common.book.Page;
import com.fiskmods.heroes.common.book.widget.Widget;
import com.fiskmods.heroes.common.book.widget.WidgetType;
import java.util.ArrayList;
import java.util.List;

/** Port fiel de JsonPage (1.7.10): dados JSON de uma pagina.
 */
public class JsonPage {
   public String id = "";
   public String header = "";
   public String text = "";
   public List<Widget> extra = new ArrayList<>();
   public List<JsonClickable> clickables = new ArrayList<>();

   public JsonPage() {
   }

   public Page build(Book book) {
      Page page = new Page(this.text, this.header).setPageId(this.id);
      page.widgets.addAll(this.extra);
      page.jsonClickables.addAll(this.clickables);

      for (Widget widget : this.extra) {
         for (WidgetType type : WidgetType.values()) {
            if (widget.type.handleType(type)) {
               type.initType(widget);
            }
         }
      }

      return page;
   }
}
