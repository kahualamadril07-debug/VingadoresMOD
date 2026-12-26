// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component;

import org.xml.sax.Attributes;

public class Header extends Paragraph {
   public final boolean localize;

   public Header(Attributes attributes) {
      super(attributes);
      this.localize = this.parseBoolean(attributes.getValue("localize"), false);
   }
}
