package com.fiskmods.heroes.client.texture;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.awt.Dimension;
import java.awt.geom.Rectangle2D.Float;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de CachedImage (1.7.10): base das imagens cacheadas do cliente.
 * O draw por Tessellator imediato vira BufferBuilder 1.21.1 (POSITION_TEX).
 */
public abstract class CachedImage {
   protected static Map<String, CachedImage> cache = new HashMap<>();
   protected ResourceLocation location;
   protected int width;
   protected int height;

   public CachedImage() {
   }

   public ResourceLocation getLocation() {
      return this.location;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public boolean isLoading() {
      return false;
   }

   public void draw(float x, float y, float width, float height, float zLevel) {
      RenderSystem.setShaderTexture(0, this.location);
      Tesselator tessellator = Tesselator.getInstance();
      BufferBuilder buffer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      buffer.addVertex(x, y + height, zLevel).setUv(0.0F, 1.0F);
      buffer.addVertex(x + width, y + height, zLevel).setUv(1.0F, 1.0F);
      buffer.addVertex(x + width, y, zLevel).setUv(1.0F, 0.0F);
      buffer.addVertex(x, y, zLevel).setUv(0.0F, 0.0F);
      BufferUploader.drawWithShader(buffer.build());
   }

   public void draw(float x, float y, float zLevel, float scale, Dimension maxSize, boolean center, Consumer<Float> orElse) {
      float w = this.width;
      float h = this.height;
      if (maxSize != null) {
         float scaleX = w / (maxSize.width < 0 ? w : maxSize.width);
         float scaleY = h / (maxSize.height < 0 ? h : maxSize.height);
         if (scaleX > 1.0F || scaleY > 1.0F) {
            scale = 1.0F / Math.max(scaleX, scaleY);
            if (center) {
               if (scaleX > scaleY) {
                  y -= this.height * (scale - 1.0F / scaleY) / 2.0F;
               } else {
                  x -= this.width * (scale - 1.0F / scaleX) / 2.0F;
               }
            }
         }
      }

      if (orElse == null || !this.isLoading()) {
         this.draw(x, y, w * scale, h * scale, zLevel);
      } else if (maxSize != null && maxSize.width > 0 && maxSize.height > 0) {
         orElse.accept(new Float(x, y, maxSize.width, maxSize.height));
      } else {
         orElse.accept(new Float(x, y, w * scale, h * scale));
      }
   }

   public void draw(float x, float y, float zLevel, float scale, Dimension maxSize, boolean center) {
      this.draw(x, y, zLevel, scale, maxSize, center, null);
   }

   public void draw(float x, float y, float zLevel, Dimension maxSize, boolean center) {
      this.draw(x, y, zLevel, 1.0F, maxSize, center);
   }

   public void draw(float x, float y, float zLevel, float scale, Dimension maxSize) {
      this.draw(x, y, zLevel, scale, maxSize, false);
   }

   public void draw(float x, float y, float zLevel, Dimension maxSize) {
      this.draw(x, y, zLevel, maxSize, false);
   }

   public void draw(float x, float y, float zLevel, float scale, Dimension maxSize, Consumer<Float> orElse) {
      this.draw(x, y, zLevel, scale, maxSize, false, orElse);
   }

   public void draw(float x, float y, float zLevel, Dimension maxSize, Consumer<Float> orElse) {
      this.draw(x, y, zLevel, 1.0F, maxSize, false, orElse);
   }

   public static CachedImage get(String path) {
      return cache.get(path);
   }
}
