package com.fiskmods.bookapi.component.text;

import com.fiskmods.heroes.common.compat.ChatFormatting;
import org.xml.sax.Attributes;

public class TextFormatted extends TextString {
   private ChatFormatting style;
   private ChatFormatting color;
   private int hex;

   public TextFormatted(Attributes attributes) {
      this.style = this.parseFormatting(attributes.getValue("style"), true);
      this.color = this.parseFormatting(attributes.getValue("color"), false);
      this.hex = this.parseHex(attributes.getValue("hex"));
   }

   private ChatFormatting parseFormatting(String s, boolean style) {
      ChatFormatting formatting = ChatFormatting.getValueByName(s);
      return formatting != null && formatting.isFancyStyling() == style ? formatting : null;
   }

   private int parseHex(String s) {
      try {
         return s != null ? Integer.decode(s) : -1;
      } catch (NumberFormatException e) {
         return -1;
      }
   }

   @Override
   public int getColor() {
      return this.hex;
   }

   @Override
   public String getContent() {
      String s = super.getContent();
      if (this.style != null) {
         s = this.style + s;
      }

      if (this.color != null) {
         s = this.color + s;
      }

      return s;
   }
}
