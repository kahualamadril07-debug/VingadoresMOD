// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.text;

public class TextString implements IText {
   public String content;

   public TextString(String content) {
      this.content = content;
   }

   public TextString() {
   }

   @Override
   public String getContent() {
      return this.content;
   }

   @Override
   public String toString() {
      return "TextString[content=" + this.content + "]";
   }
}
