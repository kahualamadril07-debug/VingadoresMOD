package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.common.game.experience.Experience;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Port fiel de ExperienceBarRenderer (fisktag 1.7.10): barra/badge de experiência da partida.
 * NOTA (1.21.1): os helpers GL do SHRenderHooks 1.7 (drawTexturedModalRect/
 * drawOutlinedString/drawOutlinedIcon/drawDropshadowIcon) viram blits/desenhos locais
 * via GuiGraphics; o outline do ícone (9 patches tintados) é aproximado pelo blit
 * central com alpha — o contorno não é reproduzido.
 */
public class ExperienceBarRenderer {
   public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("fisktag", "textures/gui/tutorial.png");
   public static final int BAR_WIDTH = 182;
   private static final Minecraft mc = Minecraft.getInstance();

   public ExperienceBarRenderer() {
   }

   public static void renderBar(GuiGraphics graphics, int x, int y, float barOffsetX, Experience experience, Integer xpDifference, float progress, float opacity) {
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
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, opacity);
      graphics.pose().pushPose();
      graphics.pose().translate(barOffsetX, 30.0F * (1.0F - progress), 0.0F);
      if (cap > 0) {
         int filled = level < 85 ? (int)((float)total / cap * 183.0F) : 182;
         graphics.blit(ICONS, left, top, 182, 5, 0.0F, 63 + material * 10, 182, 5, 256, 256);
         if (filled > 0) {
            graphics.blit(ICONS, left, top, filled, 5, 0.0F, 68 + material * 10, filled, 5, 256, 256);
         }
      }

      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      if (alpha > 4) {
         float scale = 0.6666667F;
         Font font = mc.font;
         if (xpDifference != null) {
            int c = xpDifference < 0 ? 13828127 : 16767052;
            String s = (xpDifference < 0 ? "" : "+") + SHFormatHelper.formatNumber(xpDifference);
            graphics.drawString(font, s, left + 182 - font.width(s), top - 12, c | a, false);
         }

         if (level < 85) {
            String s = SHFormatHelper.formatNumber(total);
            String text = s + " / " + SHFormatHelper.formatNumber(cap);
            graphics.pose().pushPose();
            graphics.pose().translate(x + (4 - font.width(s + " /")) * scale, top + 7, 0.0F);
            graphics.pose().scale(scale, scale, 1.0F);
            drawOutlinedString(graphics, text, 0, 0, 16777215 | a, a);
            graphics.pose().popPose();
         } else {
            String text = I18n.get("fisktag.ingame.experience.max");
            graphics.pose().pushPose();
            graphics.pose().translate(x - font.width(text) * scale / 2.0F, top + 7, 0.0F);
            graphics.pose().scale(scale, scale, 1.0F);
            drawOutlinedString(graphics, text, 0, 0, 16777215 | a, a);
            graphics.pose().popPose();
         }
      }

      graphics.pose().popPose();
      float scale = 2.0F + 2.0F * (1.0F - progress);
      graphics.pose().pushPose();
      graphics.pose().translate(left - 12 - 10.0F * (1.0F - progress), top + 2, 0.0F);
      graphics.pose().scale(scale, scale, 1.0F);
      drawIcon(graphics, -8, -8, rank, material, tier, 0.5F, opacity);
      graphics.pose().popPose();
      if (alpha > 4) {
         drawOutlinedString(graphics, String.valueOf(level), (int)(left - 12 - 10.0F * (1.0F - progress)) + 6, top + 2 + 6, 16777215 | a, a);
      }
   }

   public static void renderBadge(GuiGraphics graphics, Experience experience, float scale, float outline, float opacity) {
      int level = experience.getLevel();
      graphics.pose().pushPose();
      graphics.pose().scale(scale, scale, 1.0F);
      drawIcon(graphics, -8, -8, level, outline, opacity);
      graphics.pose().popPose();
      int alpha = Math.round(opacity * 255.0F);
      if (alpha > 4) {
         int a = alpha << 24;
         drawOutlinedString(graphics, String.valueOf(level), 6, 6, 16777215 | a, a);
      }
   }

   public static void drawIcon(GuiGraphics graphics, int x, int y, int rank, int material, int tier, float outline, float alpha) {
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      graphics.blit(ICONS, x, y, 16, 16, material * 16, 15 + tier * 16, 16, 16, 256, 256);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawIcon(GuiGraphics graphics, int x, int y, int level, float outline, float alpha) {
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      drawIcon(graphics, x, y, rank, material, tier, outline, alpha);
   }

   public static void drawDropshadowIcon(GuiGraphics graphics, int x, int y, int rank, int material, int tier, float r, float g, float b, float alpha) {
      RenderSystem.setShaderColor(r, g, b, alpha);
      graphics.blit(ICONS, x, y, 16, 16, material * 16, 15 + tier * 16, 16, 16, 256, 256);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawDropshadowIcon(GuiGraphics graphics, int x, int y, int level, float r, float g, float b, float alpha) {
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      drawDropshadowIcon(graphics, x, y, rank, material, tier, r, g, b, alpha);
   }

   /** Variante em mundo (placa de nome): ícone texturizado com tint na pose corrente. */
   public static void drawDropshadowIcon(PoseStack pose, int x, int y, int level, float r, float g, float b, float alpha) {
      int rank = level / 5;
      int material = Math.min(rank / 3, 8);
      int tier = rank < 27 ? 2 - rank % 3 : 0;
      int u = material * 16;
      int v = 15 + tier * 16;
      float f = 0.00390625F;
      Matrix4f matrix = pose.last().pose();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      buffer.addVertex(matrix, (float)x, (float)(y + 16), 0.0F).setUv(u * f, (v + 16) * f).setColor(r, g, b, alpha);
      buffer.addVertex(matrix, (float)(x + 16), (float)(y + 16), 0.0F).setUv((u + 16) * f, (v + 16) * f).setColor(r, g, b, alpha);
      buffer.addVertex(matrix, (float)(x + 16), (float)y, 0.0F).setUv((u + 16) * f, v * f).setColor(r, g, b, alpha);
      buffer.addVertex(matrix, (float)x, (float)y, 0.0F).setUv(u * f, v * f).setColor(r, g, b, alpha);
      RenderSystem.setShaderTexture(0, ICONS);
      RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      BufferUploader.drawWithShader(buffer.build());
   }

   // fiel: SHRenderHooks.drawOutlinedString original (contorno nos 4 lados + centro)
   public static void drawOutlinedString(GuiGraphics graphics, String text, int x, int y, int color, int outlineColor) {
      Font font = mc.font;
      graphics.drawString(font, text, x - 1, y, outlineColor, false);
      graphics.drawString(font, text, x + 1, y, outlineColor, false);
      graphics.drawString(font, text, x, y - 1, outlineColor, false);
      graphics.drawString(font, text, x, y + 1, outlineColor, false);
      graphics.drawString(font, text, x, y, color, false);
   }
}
