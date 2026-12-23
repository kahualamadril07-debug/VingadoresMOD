package com.fiskmods.bookapi.component;

import com.fiskmods.bookapi.client.gui.GuiSHBook;
import java.awt.Rectangle;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;

public interface IPageComponent {
   default Rectangle draw(GuiSHBook gui, FontRenderer fontRenderer, Rectangle bounds, List<Runnable> renderList) {
      return null;
   }

   default int parseInt(String s, int defValue) {
      try {
         return s != null ? Integer.parseInt(s) : defValue;
      } catch (NumberFormatException e) {
         return defValue;
      }
   }

   default float parseFloat(String s, float defValue) {
      try {
         return s != null ? Float.parseFloat(s) : defValue;
      } catch (NumberFormatException e) {
         return defValue;
      }
   }

   default boolean parseBoolean(String s, boolean defValue) {
      return s != null ? Boolean.parseBoolean(s) : defValue;
   }
}
