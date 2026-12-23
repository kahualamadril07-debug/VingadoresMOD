package com.fiskmods.heroes.common.compat;

/** Port fiel do enum EnumChatFormatting (net.minecraft.util, 1.7.10). */
public enum EnumChatFormatting {
   BLACK('0'),
   DARK_BLUE('1'),
   DARK_GREEN('2'),
   DARK_AQUA('3'),
   DARK_RED('4'),
   DARK_PURPLE('5'),
   GOLD('6'),
   GRAY('7'),
   DARK_GRAY('8'),
   BLUE('9'),
   GREEN('a'),
   AQUA('b'),
   RED('c'),
   LIGHT_PURPLE('d'),
   YELLOW('e'),
   WHITE('f'),
   OBFUSCATED('k', true),
   BOLD('l', true),
   STRIKETHROUGH('m', true),
   UNDERLINE('n', true),
   ITALIC('o', true),
   RESET('r');

   private final char formattingCode;
   private final boolean funky;

   EnumChatFormatting(char code) {
      this(code, false);
   }

   EnumChatFormatting(char code, boolean funky) {
      this.formattingCode = code;
      this.funky = funky;
   }

   public char getFormattingCode() {
      return this.formattingCode;
   }

   public boolean isFunky() {
      return this.funky;
   }

   public String toString() {
      return "\u00a7" + this.formattingCode;
   }

   public static EnumChatFormatting getByName(String name) {
      return name == null ? null : valueOf(name.toUpperCase());
   }
}
