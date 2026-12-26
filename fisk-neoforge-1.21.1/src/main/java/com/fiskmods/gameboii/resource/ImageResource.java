// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.resource;

import com.fiskmods.gameboii.Engine;
import java.awt.image.BufferedImage;
import java.util.function.Supplier;

public class ImageResource {
   protected Supplier<BufferedImage> supplier;
   private final int width;
   private final int height;

   public ImageResource(int width, int height, Supplier<BufferedImage> supplier) {
      this.width = width;
      this.height = height;
      this.supplier = supplier;
   }

   public ImageResource(int width, int height, BufferedImage[] data, int frames, int delay) {
      this(width, height, () -> data[(int)(Engine.getSystemTime() / 50L / delay % frames)]);
   }

   public ImageResource(BufferedImage image) {
      this(image.getWidth(), image.getHeight(), () -> image);
   }

   public BufferedImage get() {
      return this.supplier.get();
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }
}
