package com.fiskmods.heroes.common.book;

import com.google.common.collect.Lists;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;

/** Port fiel de Clickable (1.7.10): area clicavel de pagina do livro.
 *  NOTA (1.21.1): EnumChatFormatting vira ChatFormatting. */
public abstract class Clickable {
   public List<Rectangle> bounds = new ArrayList<>();
   public ChatFormatting color = ChatFormatting.BLACK;

   public Clickable() {
   }

   public Clickable setBounds(Rectangle... rectangles) {
      this.bounds = Lists.newArrayList(rectangles);
      return this;
   }

   public Clickable setColor(ChatFormatting format) {
      this.color = format;
      return this;
   }

   public abstract void execute(int var1);
}
