// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.resource;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.GameboiiMath;
import com.fiskmods.gameboii.sound.ISoundDispatcher;
import com.fiskmods.gameboii.sound.Sound;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;
import javax.imageio.ImageIO;

public class GameResourceLoader {
   private static final BufferedImage MISSING_IMAGE = new BufferedImage(2, 2, 1);
   private final Cartridge cartridge;
   private final IResourceProvider provider;

   public GameResourceLoader(Cartridge cartridge, IResourceProvider provider) {
      this.cartridge = cartridge;
      this.provider = provider;
   }

   public InputStream getInputStream(String path) throws IOException {
      return this.provider.getInputStream(this.cartridge, path);
   }

   public ISoundDispatcher loadSoundData(String path) throws IOException {
      return this.provider.loadSoundData(this.cartridge, path);
   }

   public BufferedImage loadImage(String path) throws IOException {
      InputStream in = this.getInputStream(path);
      return in != null ? ImageIO.read(in) : null;
   }

   public ImageResource load(String path, int width, int height) {
      try {
         BufferedImage image = this.loadImage(path);
         if (image != null) {
            return new ImageResource(width, height, () -> image);
         }

         System.err.println(String.format("Failed to load resource '%s' for cartridge %s", path, this.cartridge.id));
      } catch (IOException e) {
         System.err.println(String.format("Failed to load resource '%s' for cartridge %s", path, this.cartridge.id));
         e.printStackTrace();
      }

      AffineTransform tx = AffineTransform.getScaleInstance(width / 2.0, height / 2.0);
      AffineTransformOp op = new AffineTransformOp(tx, 1);
      return new ImageResource(width, height, () -> op.filter(MISSING_IMAGE, null));
   }

   public ImageResource loadGIF(String path, int width, int height, int delay) {
      ImageResource resource = this.load(path, width, height);
      BufferedImage image = resource.get();
      if (image == MISSING_IMAGE) {
         return resource;
      }

      BufferedImage[] data = this.getAnimationData(image, width, height);
      return new ImageResource(width, height, data, data.length, delay);
   }

   public AnimatedImageResource loadAnimation(String path, int width, int height) {
      ImageResource resource = this.load(path, width, height);
      BufferedImage image = resource.get();
      return image == MISSING_IMAGE
         ? new AnimatedImageResource(width, height, image)
         : new AnimatedImageResource(width, height, this.getAnimationData(image, width, height));
   }

   private BufferedImage[] getAnimationData(BufferedImage image, int width, int height) {
      float scale = (float)image.getWidth() / width;
      BufferedImage[] data = new BufferedImage[GameboiiMath.floor((float)image.getHeight() / height / scale)];

      for (int i = 0; i < data.length; i++) {
         data[i] = image.getSubimage(
            0, GameboiiMath.floor(i * height * scale), GameboiiMath.floor(image.getWidth() * scale), GameboiiMath.floor(height * scale)
         );
      }

      return data;
   }

   public Sound loadSound(String path, Sound.Category category) {
      try {
         ISoundDispatcher data = this.loadSoundData(path);
         if (data != null) {
            return new Sound(() -> data, category);
         }

         System.err.println(String.format("Failed to load sound '%s' for cartridge %s", path, this.cartridge.id));
      } catch (IOException e) {
         System.err.println(String.format("Failed to load sound '%s' for cartridge %s", path, this.cartridge.id));
         e.printStackTrace();
      }

      return new Sound(null, category);
   }

   public Sound loadSound(String path, int variations, Sound.Category category) {
      try {
         ISoundDispatcher[] array = new ISoundDispatcher[variations];
         Random rand = new Random();

         for (int i = 1; i <= array.length; i++) {
            ISoundDispatcher data = this.loadSoundData(path + i);
            if (data == null) {
               System.err.println(String.format("Failed to load sound '%s' for cartridge %s", path + i, this.cartridge.id));
               return new Sound(null, category);
            }

            array[i - 1] = data;
         }

         return new Sound(() -> array[rand.nextInt(variations)], category);
      } catch (IOException e) {
         System.err.println(String.format("Failed to load sound '%s' for cartridge %s", path, this.cartridge.id));
         e.printStackTrace();
         return new Sound(null, category);
      }
   }

   static {
      int i = -16777216;
      int j = -524040;
      MISSING_IMAGE.setRGB(0, 0, i);
      MISSING_IMAGE.setRGB(1, 0, j);
      MISSING_IMAGE.setRGB(0, 1, j);
      MISSING_IMAGE.setRGB(1, 1, i);
   }
}
