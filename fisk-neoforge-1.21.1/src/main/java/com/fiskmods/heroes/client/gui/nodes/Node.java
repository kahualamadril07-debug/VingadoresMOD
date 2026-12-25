package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Port dos metodos estaticos de desenho de Node (1.7.10) usados pelo HUD
 * (HudElementObjective.drawBackground/drawForeground). A arvore completa de
 * nos entra no lote de GUI (F4 resto). Adaptacao: RenderItem/Gui do 1.7.10
 * viram GuiGraphics na 1.21.1; logica de cores/escalas identica ao original.
 */
public class Node {
   protected static final float[] SCALES = new float[]{1.0F, 0.9F, 0.8F};

   public static void drawForeground(GuiGraphics graphics, FabricatorNode entry, boolean shown, float zLevel) {
      if (entry.getIcon() != null) {
         if (entry.getIcon().stack != null) {
            float f = shown ? 1.0F : 0.5F;
            RenderSystem.setShaderColor(f, f, f, 1.0F);
            graphics.renderItem(entry.getIcon().stack, -8, -8);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         } else if (entry.getIcon().texture != null) {
            int c = shown ? -1 : 8421504;
            float r = (c >> 16 & 0xFF) / 255.0F;
            float g = (c >> 8 & 0xFF) / 255.0F;
            float b = (c & 0xFF) / 255.0F;
            RenderSystem.setShaderColor(r, g, b, 1.0F);
            ResourceLocation tex = ResourceLocation.parse(entry.getIcon().texture);
            graphics.blit(tex, -8, -8, 16, 16, 0.0F, 0.0F, 16, 16, 16, 16);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         } else if (entry.getIcon().text != null) {
            int c = shown ? -1 : 8421504;
            graphics.drawCenteredString(net.minecraft.client.Minecraft.getInstance().font, entry.getIcon().text, 0, -4, c);
         }

         RenderSystem.enableBlend();
      }
   }

   public static void drawBackground(GuiGraphics graphics, int[] colors, float zLevel) {
      drawBackground(graphics, colors, null, 0.0F, 0.0F, zLevel);
   }

   public static void drawBackground(GuiGraphics graphics, int[] colors, int[] af, float f1, float f2, float zLevel) {
      Matrix4f matrix = graphics.pose().last().pose();
      for (int i = 0; i < colors.length; i++) {
         float scale = SCALES[i];

         for (int j = 0; j < (i != 0 && af != null ? 2 : 1); j++) {
            int c1 = (j == 0 ? colors : af)[i];
            int a1 = 255;
            if (j > 0) {
               a1 = (int)(a1 * f2);
               scale *= f1;
            }

            drawHexagon(matrix, scale, zLevel, c1, SHRenderHelper.blend(c1, 0, 0.33F), a1, 255);
         }
      }
   }

   private static com.mojang.blaze3d.vertex.VertexConsumer vertex(com.mojang.blaze3d.vertex.BufferBuilder buffer, Matrix4f matrix, float x, float y, float z) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      return buffer.addVertex(nx, ny, nz);
   }

   public static void drawHexagon(Matrix4f matrix, float scale, float z, int c1, int c2, int a1, int a2) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
      float r1 = (c1 >> 16 & 0xFF) / 255.0F;
      float g1 = (c1 >> 8 & 0xFF) / 255.0F;
      float b1 = (c1 & 0xFF) / 255.0F;
      float r2 = (c2 >> 16 & 0xFF) / 255.0F;
      float g2 = (c2 >> 8 & 0xFF) / 255.0F;
      float b2 = (c2 & 0xFF) / 255.0F;
      vertex(buffer, matrix, 0.0F, -13.856406F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, 12.0F * scale, -6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 12.0F * scale, -6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, 12.0F * scale, 6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 12.0F * scale, 6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, 0.0F, 13.856406F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 13.856406F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, -12.0F * scale, 6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, -12.0F * scale, 6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, -12.0F * scale, -6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, -12.0F * scale, -6.928203F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      vertex(buffer, matrix, 0.0F, 0.0F, z).setColor(r2, g2, b2, a2 / 255.0F);
      vertex(buffer, matrix, 0.0F, -13.856406F * scale, z).setColor(r1, g1, b1, a1 / 255.0F);
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      BufferUploader.drawWithShader(buffer.build());
   }
}
