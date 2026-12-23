package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Port fiel da classe ChatComponentText (net.minecraft.util, 1.7.10). */
public class ChatComponentText implements IChatComponent {
   private final String text;
   private ChatStyle style = new ChatStyle();
   private final List<IChatComponent> siblings = new ArrayList<>();

   public ChatComponentText(String text) {
      this.text = text;
   }

   public IChatComponent setChatStyle(ChatStyle style) {
      this.style = style;
      for (IChatComponent sibling : this.siblings) {
         sibling.getChatStyle().setParentStyle(style);
      }
      return this;
   }

   public ChatStyle getChatStyle() {
      return this.style;
   }

   public IChatComponent appendText(String text) {
      return this.appendSibling(new ChatComponentText(text));
   }

   public IChatComponent appendSibling(IChatComponent component) {
      component.getChatStyle().setParentStyle(this.style);
      this.siblings.add(component);
      return this;
   }

   public String getUnformattedTextForChat() {
      return this.text;
   }

   public String getUnformattedText() {
      StringBuilder sb = new StringBuilder(this.getUnformattedTextForChat());
      for (IChatComponent sibling : this.siblings) {
         sb.append(sibling.getUnformattedTextForChat());
      }
      return sb.toString();
   }

   public String getFormattedText() {
      StringBuilder sb = new StringBuilder();
      sb.append(this.style.getColor() == null ? "" : this.style.getColor());
      if (this.style.getBold()) sb.append(EnumChatFormatting.BOLD);
      if (this.style.getItalic()) sb.append(EnumChatFormatting.ITALIC);
      if (this.style.getUnderlined()) sb.append(EnumChatFormatting.UNDERLINE);
      if (this.style.getStrikethrough()) sb.append(EnumChatFormatting.STRIKETHROUGH);
      if (this.style.getObfuscated()) sb.append(EnumChatFormatting.OBFUSCATED);
      sb.append(this.text);
      for (IChatComponent sibling : this.siblings) {
         sb.append(sibling.getFormattedText());
      }
      return sb.toString();
   }

   public List<IChatComponent> getSiblings() {
      return this.siblings;
   }

   public IChatComponent createCopy() {
      ChatComponentText copy = new ChatComponentText(this.text);
      copy.setChatStyle(this.style.createShallowCopy());
      for (IChatComponent sibling : this.siblings) {
         copy.appendSibling(sibling.createCopy());
      }
      return copy;
   }

   public Iterator<IChatComponent> iterator() {
      List<IChatComponent> list = new ArrayList<>();
      list.add(this);
      list.addAll(this.siblings);
      return list.iterator();
   }
}
