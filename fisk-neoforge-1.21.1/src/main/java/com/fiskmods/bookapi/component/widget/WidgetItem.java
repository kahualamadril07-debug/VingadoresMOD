// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.widget;

import java.util.Arrays;
import org.xml.sax.Attributes;

public class WidgetItem extends Widget {
   public final String type;

   public WidgetItem(Attributes attributes) {
      super(attributes);
      this.type = attributes.getValue("type");
   }

   @Override
   public String toString() {
      return "WidgetItem[type=" + this.type + ", offset=" + Arrays.toString(this.offset) + ", scale=" + this.scale + ", align=" + this.align + "]";
   }
}
