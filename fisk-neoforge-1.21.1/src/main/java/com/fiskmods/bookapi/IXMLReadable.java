// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi;

import org.xml.sax.Attributes;

public interface IXMLReadable {
   void startElement(String var1, Attributes var2);

   void endElement(String var1);

   void endElement();
}
