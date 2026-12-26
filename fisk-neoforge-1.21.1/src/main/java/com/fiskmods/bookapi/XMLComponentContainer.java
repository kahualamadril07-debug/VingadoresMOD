// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi;

import java.util.function.Consumer;
import java.util.function.Function;
import org.xml.sax.Attributes;

public class XMLComponentContainer<T> {
   private final String name;
   private final Function<Attributes, T> constructor;
   private final Consumer<T> consumer;
   private T curr;

   public XMLComponentContainer(String name, Function<Attributes, T> func, Consumer<T> c) {
      this.name = name;
      this.constructor = func;
      this.consumer = c;
   }

   public void startElement(String qName, Attributes attributes) {
      if (qName.equals(this.name)) {
         this.curr = this.constructor.apply(attributes);
      } else if (this.curr instanceof IXMLReadable) {
         ((IXMLReadable)this.curr).startElement(qName, attributes);
      }
   }

   public void endElement(String qName) {
      if (qName.equals(this.name)) {
         if (this.curr != null) {
            this.consumer.accept(this.curr);
            if (this.curr instanceof IXMLReadable) {
               ((IXMLReadable)this.curr).endElement();
            }
         }

         this.curr = null;
      } else if (this.curr instanceof IXMLReadable) {
         ((IXMLReadable)this.curr).endElement(qName);
      }
   }
}
