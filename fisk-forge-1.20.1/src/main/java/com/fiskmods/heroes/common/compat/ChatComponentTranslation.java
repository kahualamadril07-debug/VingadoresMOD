package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/** Port fiel da classe ChatComponentTranslation (net.minecraft.util, 1.7.10). */
public class ChatComponentTranslation implements IChatComponent {
   private final String key;
   private final Object[] args;
   private ChatStyle style = new ChatStyle();
   private final List<IChatComponent> siblings = new ArrayList<>();

   public ChatComponentTranslation(String key, Object... args) {
      this.key = key;
      this.args = args;
   }

   private String translate() {
      String s = net.minecraft.client.resources.language.I18n.exists(this.key)
         ? net.minecraft.client.resources.language.I18n.get(this.key)
         : this.key;
      try {
         return String.format(Locale.ROOT, s, this.args);
      } catch (Exception e) {
         return s;
      }
   }

   public IChatComponent setChatStyle(ChatStyle style) {
      this.style = style;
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
      return this.translate();
   }

   public String getUnformattedText() {
      StringBuilder sb = new StringBuilder(this.translate());
      for (IChatComponent sibling : this.siblings) {
         sb.append(sibling.getUnformattedTextForChat());
      }
      return sb.toString();
   }

   public String getFormattedText() {
      return this.getUnformattedText();
   }

   public List<IChatComponent> getSiblings() {
      return this.siblings;
   }

   public IChatComponent createCopy() {
      ChatComponentTranslation copy = new ChatComponentTranslation(this.key, this.args);
      copy.setChatStyle(this.style.createShallowCopy());
      return copy;
   }

   public Iterator<IChatComponent> iterator() {
      List<IChatComponent> list = new ArrayList<>();
      list.add(this);
      list.addAll(this.siblings);
      return list.iterator();
   }
}
