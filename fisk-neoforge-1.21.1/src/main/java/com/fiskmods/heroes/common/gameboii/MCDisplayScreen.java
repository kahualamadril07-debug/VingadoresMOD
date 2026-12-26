// Port fiel do original 1.7.10 (Fase 5f) - tela do gameboii (DynamicTexture).
package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.gameboii.graphics.IDisplayScreen;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

/**
 * Port fiel de MCDisplayScreen (1.7.10): o canvas AWT do jogo vira
 * DynamicTexture; o quad unitario e desenhado no espaco do item.
 *
 * <p>NOTA (1.21.1): o original desenhava o quad no imediato GL (respeitando
 * a matriz corrente); aqui RenderItemGameboii expoe a PoseStack ativa em
 * activePose durante o game.draw — sem pose, apenas o upload da textura
 * (o fullscreen da GuiGameboii faz blit direto).
 */
@OnlyIn(Dist.CLIENT)
public class MCDisplayScreen implements IDisplayScreen {
   public static PoseStack activePose;

   protected final Minecraft mc = Minecraft.getInstance();
   protected DynamicTexture canvasTexture;
   protected ResourceLocation canvasLocation;
   protected com.mojang.blaze3d.platform.NativeImage pixels;

   public MCDisplayScreen() {
   }

   public ResourceLocation getCanvasLocation() {
      return this.canvasLocation;
   }

   @Override
   public void init(BufferedImage canvas, int width, int height) {
      this.canvasTexture = new DynamicTexture(TextureHelper.toNativeImage(canvas));
      this.canvasLocation = this.mc.getTextureManager().register("gameboii", this.canvasTexture);
      this.pixels = this.canvasTexture.getPixels();
   }

   @Override
   public void draw(BufferedImage canvas) {
      if (this.canvasLocation != null) {
         int width = canvas.getWidth();
         int height = canvas.getHeight();
         float h = (float) height / width;

         if (this.canvasTexture != null) {
            int[] rgb = canvas.getRGB(0, 0, width, height, null, 0, width);
            for (int y = 0; y < height; y++) {
               for (int x = 0; x < width; x++) {
                  // NOTA (1.21.1): ARGB do AWT -> RGBA do NativeImage (troca R/B)
                  int argb = rgb[y * width + x];
                  this.pixels.setPixelRGBA(x, y, (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16));
               }
            }

            this.canvasTexture.upload();
         }

         if (activePose != null) {
            Matrix4f matrix = activePose.last().pose();
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, this.canvasLocation);
            RenderSystem.disableCull();
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            buffer.addVertex(matrix, 0.0F, h, 0.0F).setUv(0.0F, 1.0F);
            buffer.addVertex(matrix, 1.0F, h, 0.0F).setUv(1.0F, 1.0F);
            buffer.addVertex(matrix, 1.0F, 0.0F, 0.0F).setUv(1.0F, 0.0F);
            buffer.addVertex(matrix, 0.0F, 0.0F, 0.0F).setUv(0.0F, 0.0F);
            BufferUploader.drawWithShader(buffer.build());
            RenderSystem.enableCull();
         }
      }
   }

   @Override
   public void clear() {
      this.canvasTexture = null;
      this.canvasLocation = null;
      this.pixels = null;
   }
}
