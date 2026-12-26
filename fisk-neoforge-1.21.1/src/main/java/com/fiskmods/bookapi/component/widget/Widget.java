// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.widget;

import com.fiskmods.bookapi.component.AlignedPageComponent;
import org.xml.sax.Attributes;

public class Widget extends AlignedPageComponent {
   public final int[] offset;
   public final float scale;

   public Widget(Attributes attributes) {
      super(attributes);
      this.offset = this.parseOffset(attributes.getValue("offset"));
      this.scale = this.parseFloat(attributes.getValue("scale"), 1.0F);
   }

   private int[] parseOffset(String s) {
      String[] astring = s.split(",");
      return astring.length > 1 ? new int[]{this.parseInt(astring[0], 0), this.parseInt(astring[1], 0)} : new int[2];
   }
}
