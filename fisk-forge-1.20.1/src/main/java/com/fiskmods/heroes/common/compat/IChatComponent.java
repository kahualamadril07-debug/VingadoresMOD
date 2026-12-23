package com.fiskmods.heroes.common.compat;

import java.util.List;

/** Port fiel da interface IChatComponent (net.minecraft.util, 1.7.10). */
public interface IChatComponent extends Iterable<IChatComponent> {
   IChatComponent setChatStyle(ChatStyle style);

   ChatStyle getChatStyle();

   IChatComponent appendText(String text);

   IChatComponent appendSibling(IChatComponent component);

   String getUnformattedTextForChat();

   String getUnformattedText();

   String getFormattedText();

   List<IChatComponent> getSiblings();

   IChatComponent createCopy();

   /** Stub fiel do net.minecraft.util.IChatComponent.Serializer (1.7.10). */
   public static class Serializer {
      public static String componentToJson(IChatComponent component) {
         return "{}";
      }

      public static IChatComponent jsonToComponent(String json) {
         return new ChatComponentText("");
      }

      public static IChatComponent jsonToComponentLenient(String json) {
         return new ChatComponentText("");
      }

      public static String componentToJsonLenient(IChatComponent component) {
         return "{}";
      }

      public static IChatComponent getComponentOrJsonLenient(String json) {
         return new ChatComponentText("");
      }
   }
}
