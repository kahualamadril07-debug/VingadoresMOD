// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.text;

import net.minecraft.ChatFormatting;
import org.xml.sax.Attributes;

/**
 * Port fiel de TextFormatted (1.7.10): EnumChatFormatting vira ChatFormatting.
 * A deteccao estilo/cor usa getColorValue() (nulo para estilos) — equivalente
 * ao isFormat do enum 1.7 (func_96301_b).
 */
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
      // NOTA (1.21.1): EnumChatFormatting.getFromName/isFormat sem equivalentes
      // diretos confirmados — mapa de nomes conhecido (reset omitido)
      if (s == null) {
         return null;
      }

      return switch (s) {
         case "bold" -> style ? ChatFormatting.BOLD : null;
         case "italic" -> style ? ChatFormatting.ITALIC : null;
         case "underlined" -> style ? ChatFormatting.UNDERLINED : null;
         case "strikethrough" -> style ? ChatFormatting.STRIKETHROUGH : null;
         case "obfuscated" -> style ? ChatFormatting.OBFUSCATED : null;
         case "black" -> style ? null : ChatFormatting.BLACK;
         case "dark_blue" -> style ? null : ChatFormatting.DARK_BLUE;
         case "dark_green" -> style ? null : ChatFormatting.DARK_GREEN;
         case "dark_aqua" -> style ? null : ChatFormatting.DARK_AQUA;
         case "dark_red" -> style ? null : ChatFormatting.DARK_RED;
         case "dark_purple" -> style ? null : ChatFormatting.DARK_PURPLE;
         case "gold" -> style ? null : ChatFormatting.GOLD;
         case "gray" -> style ? null : ChatFormatting.GRAY;
         case "dark_gray" -> style ? null : ChatFormatting.DARK_GRAY;
         case "blue" -> style ? null : ChatFormatting.BLUE;
         case "green" -> style ? null : ChatFormatting.GREEN;
         case "aqua" -> style ? null : ChatFormatting.AQUA;
         case "red" -> style ? null : ChatFormatting.RED;
         case "light_purple" -> style ? null : ChatFormatting.LIGHT_PURPLE;
         case "yellow" -> style ? null : ChatFormatting.YELLOW;
         case "white" -> style ? null : ChatFormatting.WHITE;
         default -> null;
      };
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
