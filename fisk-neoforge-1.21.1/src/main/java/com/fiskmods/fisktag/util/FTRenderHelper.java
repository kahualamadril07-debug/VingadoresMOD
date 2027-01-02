package com.fiskmods.fisktag.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Port de FTRenderHelper (fisktag 1.7.10): helpers de texto escalado e quads de GUI.
 * NOTA (1.21.1): o pipeline vira GuiGraphics (pose + drawString/blit/fill); o texture
 * a desenhar passa a ser parâmetro explícito (no 1.7 era o bind GL corrente) e o
 * renderIcon de IIcon (removido) usa o ItemStack moderno.
 */
public class FTRenderHelper {
   private static Minecraft mc = Minecraft.getInstance();
   private static float zLevel = 0.0F;

   public FTRenderHelper() {
   }

   public static void drawScaledString(GuiGraphics graphics, String s, int x, int y, int color, float scale) {
      graphics.pose().pushPose();
      graphics.pose().translate(x, y, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      graphics.drawString(FTRenderHelper.mc.font, s, 0, 0, color, false);
      graphics.pose().popPose();
   }

   public static void drawScaledCenteredString(GuiGraphics graphics, String s, int x, int y, int color, float scale) {
      drawScaledString(graphics, s, x - (int)(FTRenderHelper.mc.font.width(s) * scale / 2.0F), y, color, scale);
   }

   public static void drawTexturedModalRect(GuiGraphics graphics, net.minecraft.resources.ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
      graphics.blit(texture, x, y, width, height, u, v, width, height, 256, 256);
   }

   public static void drawRect(GuiGraphics graphics, int x, int y, int width, int height) {
      graphics.fill(x, y, x + width, y + height, -1);
   }

   public static void renderIcon(GuiGraphics graphics, net.minecraft.world.item.ItemStack stack, int x, int y) {
      graphics.pose().pushPose();
      graphics.pose().translate(x + 8, y + 8, 0.0F);
      graphics.pose().scale(1.0F, 1.0F, 1.0F);
      graphics.renderItem(stack, -8, -8);
      graphics.pose().popPose();
   }
}
