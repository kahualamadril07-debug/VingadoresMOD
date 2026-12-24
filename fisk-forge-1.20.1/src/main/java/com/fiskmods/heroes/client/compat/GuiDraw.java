package com.fiskmods.heroes.client.compat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Stub fiel de codechicken.lib.gui.GuiDraw (1.7.10, NEI). */
public class GuiDraw {
   public static void drawRect(int x1, int y1, int x2, int y2, int color) { }
   public static void drawTexturedModalRect(int x, int y, int u, int v, int w, int h) { }
   public static void drawString(String text, int x, int y, int color) { }
   public static void drawCenteredString(String text, int x, int y, int color) { }
   public static void drawItem(ItemStack stack, int x, int y) { }
   public static void drawItemStack(ItemStack stack, int x, int y, String overlay) { }
   public static int getStringWidth(String text) { return text.length() * 6; }
   public static void drawGradientRect(int x1, int y1, int x2, int y2, int color1, int color2) { }
}
