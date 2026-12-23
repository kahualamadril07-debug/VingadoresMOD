package com.fiskmods.heroes.common.book;

import com.google.common.collect.Lists;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public abstract class Clickable {
   public List<Rectangle> bounds = new ArrayList<>();
   public EnumChatFormatting color = EnumChatFormatting.BLACK;

   public Clickable() {
   }

   public Clickable setBounds(Rectangle... rectangles) {
      this.bounds = Lists.newArrayList(rectangles);
      return this;
   }

   public Clickable setColor(EnumChatFormatting format) {
      this.color = format;
      return this;
   }

   public abstract void execute(int var1);
}
