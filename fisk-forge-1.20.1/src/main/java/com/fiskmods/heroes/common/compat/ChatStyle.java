package com.fiskmods.heroes.common.compat;

/** Port fiel da classe ChatStyle (net.minecraft.util, 1.7.10) — nucleo usado pelo mod. */
public class ChatStyle {
   private ChatStyle parentStyle;
   private EnumChatFormatting color;
   private Boolean bold;
   private Boolean italic;
   private Boolean underlined;
   private Boolean strikethrough;
   private Boolean obfuscated;

   public EnumChatFormatting getColor() {
      return this.color == null ? (this.parentStyle != null ? this.parentStyle.getColor() : null) : this.color;
   }

   public ChatStyle setColor(EnumChatFormatting color) {
      this.color = color;
      return this;
   }

   public boolean getBold() {
      return this.bold == null ? (this.parentStyle != null && this.parentStyle.getBold()) : this.bold;
   }

   public ChatStyle setBold(Boolean bold) {
      this.bold = bold;
      return this;
   }

   public boolean getItalic() {
      return this.italic == null ? (this.parentStyle != null && this.parentStyle.getItalic()) : this.italic;
   }

   public ChatStyle setItalic(Boolean italic) {
      this.italic = italic;
      return this;
   }

   public boolean getUnderlined() {
      return this.underlined == null ? (this.parentStyle != null && this.parentStyle.getUnderlined()) : this.underlined;
   }

   public ChatStyle setUnderlined(Boolean underlined) {
      this.underlined = underlined;
      return this;
   }

   public boolean getStrikethrough() {
      return this.strikethrough == null ? (this.parentStyle != null && this.parentStyle.getStrikethrough()) : this.strikethrough;
   }

   public ChatStyle setStrikethrough(Boolean strikethrough) {
      this.strikethrough = strikethrough;
      return this;
   }

   public boolean getObfuscated() {
      return this.obfuscated == null ? (this.parentStyle != null && this.parentStyle.getObfuscated()) : this.obfuscated;
   }

   public ChatStyle setObfuscated(Boolean obfuscated) {
      this.obfuscated = obfuscated;
      return this;
   }

   public ChatStyle setParentStyle(ChatStyle parent) {
      this.parentStyle = parent;
      return this;
   }

   public ChatStyle createShallowCopy() {
      ChatStyle style = new ChatStyle();
      style.bold = this.bold;
      style.italic = this.italic;
      style.strikethrough = this.strikethrough;
      style.underlined = this.underlined;
      style.obfuscated = this.obfuscated;
      style.color = this.color;
      return style;
   }
}
