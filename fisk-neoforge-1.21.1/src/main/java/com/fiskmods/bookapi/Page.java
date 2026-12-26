// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi;

import com.fiskmods.bookapi.component.Header;
import com.fiskmods.bookapi.component.IPageComponent;
import com.fiskmods.bookapi.component.Paragraph;
import com.fiskmods.bookapi.component.widget.WidgetItem;
import java.util.ArrayList;
import java.util.List;
import org.xml.sax.Attributes;

public class Page implements IXMLReadable {
   public final String id;
   private final List<IPageComponent> components = new ArrayList<>();
   private XMLComponentContainer header = new XMLComponentContainer<>("header", Header::new, this.components::add);
   private XMLComponentContainer text = new XMLComponentContainer<>("text", Paragraph::new, this.components::add);
   private XMLComponentContainer item = new XMLComponentContainer<>("item", WidgetItem::new, this.components::add);

   public Page(String id) {
      this.id = id;
   }

   public Page(Attributes attributes) {
      this(attributes.getValue("id"));
   }

   public List<IPageComponent> getComponents() {
      return this.components;
   }

   @Override
   public void startElement(String qName, Attributes attributes) {
      this.header.startElement(qName, attributes);
      this.text.startElement(qName, attributes);
      this.item.startElement(qName, attributes);
   }

   @Override
   public void endElement(String qName) {
      this.header.endElement(qName);
      this.text.endElement(qName);
      this.item.endElement(qName);
   }

   @Override
   public void endElement() {
      this.header = null;
      this.text = null;
      this.item = null;
   }

   @Override
   public String toString() {
      return "Page[id=" + this.id + ", components=" + this.components + "]";
   }
}
