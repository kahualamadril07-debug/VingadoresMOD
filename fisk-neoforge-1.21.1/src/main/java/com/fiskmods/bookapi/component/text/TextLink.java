// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.text;

import net.minecraft.ChatFormatting;
import org.xml.sax.Attributes;

/**
 * Port fiel de TextLink (1.7.10): EnumChatFormatting.BLUE vira ChatFormatting.BLUE.
 */
public class TextLink extends TextString {
   public final String link;

   public TextLink(Attributes attributes) {
      this.link = attributes.getValue("id");
   }

   @Override
   public String getContent() {
      return ChatFormatting.BLUE + super.getContent();
   }

   @Override
   public String toString() {
      return "TextLink[link=" + this.link + ", content=" + this.content + "]";
   }
}
