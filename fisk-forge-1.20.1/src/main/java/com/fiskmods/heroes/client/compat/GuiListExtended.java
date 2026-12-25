package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.gui.GuiListExtended (1.7.10). */
public class GuiListExtended {
   public interface IGuiListEntry {
      void drawEntry(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean hovered);
      boolean mousePressed(int index, int mouseX, int mouseY, int button, int relX, int relY);
      void mouseReleased(int index, int x, int y, int mouseEvent, int relX, int relY);
   }
   public int width;
   public int height;
   protected java.util.List entries = new java.util.ArrayList();
}
