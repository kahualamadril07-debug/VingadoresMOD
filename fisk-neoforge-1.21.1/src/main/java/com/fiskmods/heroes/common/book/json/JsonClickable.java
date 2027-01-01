package com.fiskmods.heroes.common.book.json;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;

/** Port fiel de JsonClickable (1.7.10): area clicavel de pagina (EnumChatFormatting -> ChatFormatting). */
public class JsonClickable {
   private String link;
   private String align;
   private List<Rectangle> bounds;
   private ChatFormatting color;

   public JsonClickable() {
   }

   public String getLink() {
      if (this.link == null) {
         this.link = "";
      }

      return this.link;
   }

   public String getAlignment() {
      if (this.align == null) {
         this.align = "left";
      }

      return this.align;
   }

   public List<Rectangle> getBounds() {
      if (this.bounds == null) {
         this.bounds = new ArrayList<>();
      }

      return this.bounds;
   }

   public ChatFormatting getColor() {
      if (this.color == null) {
         this.color = ChatFormatting.BLACK;
      }

      return this.color;
   }
}
