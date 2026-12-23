package com.fiskmods.fisktag.util;

import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ItemRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.IIcon;
import com.fiskmods.heroes.client.compat.GL11;

public class FTRenderHelper {
   private static Minecraft mc = Minecraft.getMinecraft();
   private static ItemRenderer itemRenderer = new ItemRenderer(mc);
   private static float zLevel = 0.0F;

   public FTRenderHelper() {
   }

   public static void drawScaledString(String s, int x, int y, int color, float scale) {
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, 0.0F);
      GL11.glScalef(scale, scale, scale);
      mc.fontRendererObj.drawStringWithShadow(s, 0, 0, color);
      GL11.glPopMatrix();
   }

   public static void drawScaledCenteredString(String s, int x, int y, int color, float scale) {
      drawScaledString(s, x - (int)(mc.fontRendererObj.getStringWidth(s) * scale / 2.0F), y, color, scale);
   }

   public static void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
      float f = 0.00390625F;
      float f1 = 0.00390625F;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + height, zLevel, u * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y + height, zLevel, (u + width) * f, (v + height) * f1);
      tessellator.addVertexWithUV(x + width, y, zLevel, u * f, v * f1);
      tessellator.addVertexWithUV(x, y, zLevel, u * f, v * f1);
      tessellator.draw();
   }

   public static void drawRect(int x, int y, int width, int height) {
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3008);
      drawTexturedModalRect(x, y, 0, 0, width, height);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
   }

   public static void renderIcon(IIcon iicon) {
      GL11.glPushMatrix();
      mc.getTextureManager().bindTexture(mc.getTextureManager().getResourceLocation(1));
      Tessellator tessellator = Tessellator.instance;
      float f = iicon.getMinU();
      float f1 = iicon.getMaxU();
      float f2 = iicon.getMinV();
      float f3 = iicon.getMaxV();
      float scale = 1.0F;
      GL11.glTranslatef(0.5F, 1.5F, -0.5F);
      GL11.glScalef(-scale, -scale, scale);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glEnable(3008);
      ItemRenderer.renderItemIn2D(tessellator, f1, f2, f, f3, iicon.getIconWidth() * 2, iicon.getIconHeight(), 0.0625F);
      GL11.glPopMatrix();
   }
}
