package com.fiskmods.fisktag.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

public class FTRenderHelper {
   private static Minecraft mc = Minecraft.func_71410_x();
   private static ItemRenderer itemRenderer = new ItemRenderer(mc);
   private static float zLevel = 0.0F;

   public FTRenderHelper() {
   }

   public static void drawScaledString(String s, int x, int y, int color, float scale) {
      GL11.glPushMatrix();
      GL11.glTranslatef(x, y, 0.0F);
      GL11.glScalef(scale, scale, scale);
      mc.field_71466_p.func_78261_a(s, 0, 0, color);
      GL11.glPopMatrix();
   }

   public static void drawScaledCenteredString(String s, int x, int y, int color, float scale) {
      drawScaledString(s, x - (int)(mc.field_71466_p.func_78256_a(s) * scale / 2.0F), y, color, scale);
   }

   public static void drawTexturedModalRect(int x, int y, int u, int v, int width, int height) {
      float f = 0.00390625F;
      float f1 = 0.00390625F;
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x, y + height, zLevel, u * f, (v + height) * f1);
      tessellator.func_78374_a(x + width, y + height, zLevel, (u + width) * f, (v + height) * f1);
      tessellator.func_78374_a(x + width, y, zLevel, u * f, v * f1);
      tessellator.func_78374_a(x, y, zLevel, u * f, v * f1);
      tessellator.func_78381_a();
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
      mc.func_110434_K().func_110577_a(mc.func_110434_K().func_130087_a(1));
      Tessellator tessellator = Tessellator.field_78398_a;
      float f = iicon.func_94209_e();
      float f1 = iicon.func_94212_f();
      float f2 = iicon.func_94206_g();
      float f3 = iicon.func_94210_h();
      float scale = 1.0F;
      GL11.glTranslatef(0.5F, 1.5F, -0.5F);
      GL11.glScalef(-scale, -scale, scale);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glEnable(3008);
      ItemRenderer.func_78439_a(tessellator, f1, f2, f, f3, iicon.func_94211_a() * 2, iicon.func_94216_b(), 0.0625F);
      GL11.glPopMatrix();
   }
}
