package com.fiskmods.heroes.common.book.widget;

import java.awt.Point;
import java.util.Locale;

/** Port fiel de WidgetAlignment (1.7.10): alinhamento horizontal de widget do livro. */
public enum WidgetAlignment {
   LEFT {
      @Override
      public Point offset(Widget widget, int x, int y, int pageWidth) {
         return new Point(widget.x + x, widget.y + y);
      }
   },
   RIGHT {
      @Override
      public Point offset(Widget widget, int x, int y, int pageWidth) {
         return new Point(Math.round(-widget.x + x + pageWidth - widget.getWidth(x, y, pageWidth)), widget.y + y);
      }
   },
   CENTER {
      @Override
      public Point offset(Widget widget, int x, int y, int pageWidth) {
         return new Point(Math.round(widget.x + x + (pageWidth - widget.getWidth(x, y, pageWidth)) / 2.0F), widget.y + y);
      }
   };

   WidgetAlignment() {
   }

   public abstract Point offset(Widget var1, int var2, int var3, int var4);

   public static WidgetAlignment get(String name) {
      WidgetAlignment align = valueOf(name.toUpperCase(Locale.ROOT));
      return align != null ? align : LEFT;
   }
}
