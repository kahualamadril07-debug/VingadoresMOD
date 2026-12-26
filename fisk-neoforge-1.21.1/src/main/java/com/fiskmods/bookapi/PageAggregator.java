// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.function.Consumer;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public class PageAggregator extends DefaultHandler {
   private List<Page> pages;
   private XMLComponentContainer page = new XMLComponentContainer<>("page", Page::new, t -> this.pages.add(t));
   public static final PageAggregator.Data DATA = new PageAggregator.Data();

   public PageAggregator() {
   }

   public static void aggregate(InputStream in, List<Page> list) {
      SAXParserFactory factory = SAXParserFactory.newInstance();

      try {
         SAXParser parser = factory.newSAXParser();
         PageAggregator handler = new PageAggregator();
         parser.parse(in, handler);
         if (handler.pages != null) {
            list.addAll(handler.pages);
         }
      } catch (ParserConfigurationException | SAXException | IOException e) {
         e.printStackTrace();
      }
   }

   public List<Page> getPages() {
      return this.pages;
   }

   @Override
   public void startDocument() {
      DATA.push();
   }

   @Override
   public void endDocument() {
      DATA.pop();
   }

   @Override
   public void startElement(String uri, String localName, String qName, Attributes attributes) {
      if (qName.equals("pages")) {
         this.pages = new ArrayList<>();
      } else if (this.pages != null) {
         this.page.startElement(qName, attributes);
      }

      DATA.clear();
   }

   @Override
   public void endElement(String uri, String localName, String qName) {
      if (this.pages != null) {
         if (qName.equals("pages")) {
            this.page = null;
         } else {
            this.page.endElement(qName);
         }
      }
   }

   @Override
   public void characters(char[] ch, int start, int length) throws SAXException {
      DATA.append(new String(ch, start, length));
   }

   public static class Data {
      private Stack<StringBuilder> stack = new Stack<>();

      public Data() {
      }

      public void push() {
         this.stack.add(new StringBuilder());
      }

      public void pop() {
         this.stack.pop();
      }

      public void append(CharSequence s) {
         this.stack.lastElement().append(s);
      }

      public void clear() {
         this.stack.lastElement().setLength(0);
      }

      public boolean isEmpty() {
         return this.stack.lastElement().length() == 0;
      }

      public String get() {
         return this.stack.lastElement().toString();
      }

      public void dump(Consumer<String> c) {
         StringBuilder data = this.stack.lastElement();
         if (data.length() > 0) {
            c.accept(data.toString());
            data.setLength(0);
         }
      }
   }
}
