package com.fiskmods.bookapi.component;

import com.fiskmods.bookapi.TextAlignment;
import org.xml.sax.Attributes;

public abstract class AlignedPageComponent implements IPageComponent {
   public final TextAlignment align;

   public AlignedPageComponent(Attributes attributes) {
      this.align = TextAlignment.get(attributes.getValue("align"));
   }
}
