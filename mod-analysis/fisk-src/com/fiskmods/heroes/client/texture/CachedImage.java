package com.fiskmods.heroes.client.texture;

import java.awt.Dimension;
import java.awt.geom.Rectangle2D.Float;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public abstract class CachedImage {
   protected static Minecraft mc = Minecraft.func_71410_x();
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
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      mc.func_110434_K().func_110577_a(this.location);
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x, y + height, zLevel, 0.0, 1.0);
      tessellator.func_78374_a(x + width, y + height, zLevel, 1.0, 1.0);
      tessellator.func_78374_a(x + width, y, zLevel, 1.0, 0.0);
      tessellator.func_78374_a(x, y, zLevel, 0.0, 0.0);
      tessellator.func_78381_a();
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

   public void draw(float x, float y, float zLevel, Dimension maxSize, boolean center, Consumer<Float> orElse) {
      this.draw(x, y, zLevel, 1.0F, maxSize, center, orElse);
   }

   public void draw(float x, float y, float zLevel, float scale, Dimension maxSize, Consumer<Float> orElse) {
      this.draw(x, y, zLevel, scale, maxSize, false, orElse);
   }

   public void draw(float x, float y, float zLevel, Dimension maxSize, Consumer<Float> orElse) {
      this.draw(x, y, zLevel, maxSize, false, orElse);
   }

   public static CachedImage get(String path) {
      return cache.get(path);
   }
}
