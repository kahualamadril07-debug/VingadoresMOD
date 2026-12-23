package com.fiskmods.bookapi.component.text;

import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import org.xml.sax.Attributes;

public class TextLink extends TextString {
   public final String link;

   public TextLink(Attributes attributes) {
      this.link = attributes.getValue("id");
   }

   @Override
   public String getContent() {
      return EnumChatFormatting.BLUE + super.getContent();
   }

   @Override
   public String toString() {
      return "TextLink[link=" + this.link + ", content=" + this.content + "]";
   }
}
