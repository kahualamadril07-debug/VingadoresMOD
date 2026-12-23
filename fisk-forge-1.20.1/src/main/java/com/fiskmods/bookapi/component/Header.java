package com.fiskmods.bookapi.component;

import org.xml.sax.Attributes;

public class Header extends Paragraph {
   public final boolean localize;

   public Header(Attributes attributes) {
      super(attributes);
      this.localize = this.parseBoolean(attributes.getValue("localize"), false);
   }
}
