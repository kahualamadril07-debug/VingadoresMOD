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
}
