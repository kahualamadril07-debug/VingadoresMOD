package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.util.SHFormatHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class ExperienceBarRenderer {
   public static final ResourceLocation ICONS = new ResourceLocation("fisktag", "textures/gui/tutorial.png");
   public static final int BAR_WIDTH = 182;
   private static final Minecraft mc = Minecraft.getMinecraft();

   public ExperienceBarRenderer() {
   }

   public static void renderBar(int x, int y, float barOffsetX, Experience experience, Integer xpDifference, float progress, float opacity) {
      int total = experience.getTotal();
      int level = experience.getLevel();
      int cap = Experience.xpBarCap(level);
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      int left = x - 91;
      int top = y;
      int alpha = Math.round(opacity * 255.0F);
      int a = alpha << 24;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, opacity);
      GL11.glPushMatrix();
      GL11.glTranslatef(barOffsetX, 30.0F * (1.0F - progress), 0.0F);
      mc.getTextureManager().bindTexture(ICONS);
      if (cap > 0) {
         int filled = level < 85 ? (int)((float)total / cap * 183.0F) : 182;
         SHRenderHooks.drawTexturedModalRect(left, top, 0.0F, 0, 63 + material * 10, 182, 5);
         if (filled > 0) {
            SHRenderHooks.drawTexturedModalRect(left, top, 0.0F, 0, 68 + material * 10, filled, 5);
         }
      }

      if (alpha > 4) {
         float scale = 0.6666667F;
         if (xpDifference != null) {
            int c = xpDifference < 0 ? 13828127 : 16767052;
            String s = (xpDifference < 0 ? "" : "+") + SHFormatHelper.formatNumber(xpDifference);
            mc.fontRendererObj.drawStringWithShadow(s, left + 182 - mc.fontRendererObj.getStringWidth(s), top - 12, c | a);
         }

         if (level < 85) {
            String s = SHFormatHelper.formatNumber(total);
            String text = s + " / " + SHFormatHelper.formatNumber(cap);
            GL11.glTranslatef(x + (4 - mc.fontRendererObj.getStringWidth(s + " /")) * scale, top + 7, 0.0F);
            GL11.glScalef(scale, scale, 1.0F);
            SHRenderHooks.drawOutlinedString(text, 0, 0, 16777215 | a, a);
         } else {
            String text = I18n.format("fisktag.ingame.experience.max", new Object[0]);
            GL11.glTranslatef(x - mc.fontRendererObj.getStringWidth(text) * scale / 2.0F, top + 7, 0.0F);
            GL11.glScalef(scale, scale, 1.0F);
            SHRenderHooks.drawOutlinedString(text, 0, 0, 16777215 | a, a);
         }
      }

      GL11.glPopMatrix();
      float scale = 2.0F + 2.0F * (1.0F - progress);
      GL11.glPushMatrix();
      GL11.glTranslatef(left - 12 - 10.0F * (1.0F - progress), top + 2, 0.0F);
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, 1.0F);
      drawIcon(-8, -8, rank, material, tier, 0.5F, opacity);
      GL11.glPopMatrix();
      if (alpha > 4) {
         SHRenderHooks.drawOutlinedString(String.valueOf(level), 6, 6, 16777215 | a, a);
      }

      GL11.glPopMatrix();
   }

   public static void renderBadge(Experience experience, float scale, float outline, float opacity) {
      int level = experience.getLevel();
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, 1.0F);
      drawIcon(-8, -8, level, outline, opacity);
      GL11.glPopMatrix();
      int alpha = Math.round(opacity * 255.0F);
      if (alpha > 4) {
         int a = alpha << 24;
         SHRenderHooks.drawOutlinedString(String.valueOf(level), 6, 6, 16777215 | a, a);
      }
   }

   public static void drawIcon(int x, int y, int rank, int material, int tier, float outline, float alpha) {
      mc.getTextureManager().bindTexture(ICONS);
      SHRenderHooks.drawOutlinedIcon(x, y, material * 16, 15 + tier * 16, 16, 16, outline, 0, alpha);
   }

   public static void drawIcon(int x, int y, int level, float outline, float alpha) {
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      drawIcon(x, y, rank, material, tier, outline, alpha);
   }

   public static void drawDropshadowIcon(int x, int y, int rank, int material, int tier, float r, float g, float b, float alpha) {
      mc.getTextureManager().bindTexture(ICONS);
      SHRenderHooks.drawDropshadowIcon(x, y, material * 16, 15 + tier * 16, 16, 16, r, g, b, alpha);
   }

   public static void drawDropshadowIcon(int x, int y, int level, float r, float g, float b, float alpha) {
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      drawDropshadowIcon(x, y, rank, material, tier, r, g, b, alpha);
   }
}
