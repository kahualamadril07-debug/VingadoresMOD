// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.component.text;

import com.fiskmods.bookapi.client.gui.AlignedPosition;
import com.fiskmods.bookapi.client.gui.GuiSHBook;
import java.util.List;
import net.minecraft.client.gui.Font;

/**
 * Port fiel de IText (1.7.10): as larguras do FontRenderer viram Font.width
 * (a de um caractere via String de um char, equivalente no 1.21.1).
 */
public interface IText {
   int HEIGHT = 8;

   String getContent();

   default int getColor() {
      return -1;
   }

   default void draw(GuiSHBook gui, Font fontRenderer, int pageWidth, int maxWidth, AlignedPosition pos, List<Runnable> renderList) {
      this.drawFormattedStringToWidth(fontRenderer, this.getContent(), pageWidth, maxWidth, pos, renderList);
   }

   default void drawFormattedStringToWidth(Font fontRenderer, String s, int pageWidth, int maxWidth, AlignedPosition pos, List<Runnable> renderList) {
      int w = sizeStringToWidth(fontRenderer, s, maxWidth - pos.offsetX());
      if (s.length() <= w) {
         pos.addText(fontRenderer, s, this.getColor());
      } else {
         char c = s.charAt(w);
         String line = s.substring(0, w);
         String nextLine = getFormatFromString(line) + s.substring(w + (c != ' ' && c != '\n' ? 0 : 1));
         pos.addText(fontRenderer, line, this.getColor());
         pos.drawLine(pageWidth, renderList);
         pos.newLine();
         this.drawFormattedStringToWidth(fontRenderer, nextLine, pageWidth, maxWidth, pos, renderList);
      }
   }

   static int sizeStringToWidth(Font fontRenderer, String s, int maxWidth) {
      int i = s.length();
      int j = 0;
      int k = 0;
      int l = -1;
      boolean flag = false;

      while (k < i) {
         char c = s.charAt(k);
         switch (c) {
            case '\n':
               k--;
               break;
            case ' ':
               l = k;
            default:
               j += fontRenderer.width(String.valueOf(c));
               if (flag) {
                  j++;
               }
               break;
            case '§':
               if (k < i - 1) {
                  char c1 = s.charAt(++k);
                  if (c1 == 'l' || c1 == 'L') {
                     flag = true;
                  } else if (c1 == 'r' || c1 == 'R' || isFormatColor(c1)) {
                     flag = false;
                  }
               }
         }

         if (c == '\n') {
            l = ++k;
            break;
         }

         if (j > maxWidth) {
            break;
         }

         k++;
      }

      return k != i && l != -1 && l < k ? l : k;
   }

   static boolean isFormatColor(char c) {
      return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
   }

   static boolean isFormatSpecial(char c) {
      return c >= 'k' && c <= 'o' || c >= 'K' && c <= 'O' || c == 'r' || c == 'R';
   }

   static String getFormatFromString(String s) {
      String s1 = "";
      int i = -1;
      int j = s.length();

      while ((i = s.indexOf(167, i + 1)) != -1) {
         if (i < j - 1) {
            char c = s.charAt(i + 1);
            if (isFormatColor(c)) {
               s1 = "§" + c;
            } else if (isFormatSpecial(c)) {
               s1 = s1 + "§" + c;
            }
         }
      }

      return s1;
   }
}
