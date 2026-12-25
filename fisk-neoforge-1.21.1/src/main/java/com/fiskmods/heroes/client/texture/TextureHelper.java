package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.platform.NativeImage;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de TextureHelper (1.7.10): leitura e manipulação AWT de texturas.
 * - registerIcon/isBoundTexture/getDownloadImage/ImageBufferSimple dependem do atlas
 *   e do download de texturas 1.7.10 (IIconRegister/ThreadDownloadImageData) — entram
 *   com o lote pack/atlas do 1.21.1; toNativeImage é a ponte AWT -> NativeImage.
 */
public class TextureHelper {
   public static final ResourceLocation NULL_TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/null.png");
   public static final ResourceLocation RES_ITEM_GLINT = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/enchanted_item_glint.png");
   public static final ResourceLocation MISSING_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "missingno");

   public TextureHelper() {
   }

   public static void drawImage(String path, int x, int y, float zLevel, Dimension maxSize) {
      LazyCachedImage.getOrLoad(path).draw(x, y, zLevel, maxSize);
   }

   public static void drawImage(String path, int x, int y, float zLevel, float scale, Dimension maxSize) {
      LazyCachedImage.getOrLoad(path).draw(x, y, zLevel, scale, maxSize);
   }

   public static Dimension getImageSize(String path) {
      CachedImage image = CachedImage.get(path);
      return image != null ? new Dimension(image.getWidth(), image.getHeight()) : new Dimension();
   }

   public static int getImageWidth(String path) {
      return getImageSize(path).width;
   }

   public static int getImageHeight(String path) {
      return getImageSize(path).height;
   }

   public static BufferedImage createCopy(BufferedImage image, int width, int height) {
      BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
      Graphics2D g = copy.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      g.drawImage(image, 0, 0, width, height, null);
      g.dispose();
      return copy;
   }

   public static BufferedImage readImage(ResourceManager manager, ResourceLocation location) throws IOException {
      Resource resource = manager.getResource(location).orElseThrow(() -> new IOException("Missing resource: " + location));
      try (InputStream stream = resource.open()) {
         return ImageIO.read(stream);
      }
   }

   public static BufferedImage modifyTexture(BufferedImage src, BufferedImage other, TextureOperation operation) {
      int width = Math.max(src.getWidth(), other.getWidth());
      int height = Math.max(src.getHeight(), other.getHeight());
      src = createCopy(src, width, height);
      other = createCopy(other, width, height);
      int[] srcData = ((DataBufferInt) src.getRaster().getDataBuffer()).getData();
      int[] otherData = ((DataBufferInt) other.getRaster().getDataBuffer()).getData();

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            int i = x + y * width;
            srcData[i] = operation.apply(srcData[i], otherData[i]);
         }
      }

      return src;
   }

   public static BufferedImage hueShiftTexture(BufferedImage src, float degrees) {
      float hueShift = degrees / 360.0F;
      int width = src.getWidth();
      int height = src.getHeight();
      src = createCopy(src, width, height);
      int[] data = ((DataBufferInt) src.getRaster().getDataBuffer()).getData();

      for (int x = 0; x < width; x++) {
         for (int y = 0; y < height; y++) {
            int i = x + y * width;
            int[] rgb = SHRenderHelper.hexToRGBI(data[i]);
            float[] hsb = Color.RGBtoHSB(rgb[0], rgb[1], rgb[2], null);
            data[i] = data[i] & 0xFF000000 | Color.HSBtoRGB((hsb[0] + hueShift) % 1.0F, hsb[1], hsb[2]) & 16777215;
         }
      }

      return src;
   }

   public static BufferedImage blackAndWhiteTexture(BufferedImage src) {
      int w = src.getWidth();
      int h = src.getHeight();
      src = createCopy(src, w, h);
      int[] data = ((DataBufferInt) src.getRaster().getDataBuffer()).getData();

      for (int x = 0; x < w; x++) {
         for (int y = 0; y < h; y++) {
            int i = x + y * w;
            int r = data[i] >> 16 & 0xFF;
            int g = data[i] >> 8 & 0xFF;
            int b = data[i] & 0xFF;
            int var12;
            int var13;
            r = var12 = var13 = Math.min(Math.round(r * 0.3F + g * 0.59F + b * 0.11F), 255);
            data[i] = data[i] & 0xFF000000 | r << 16 | var12 << 8 | var13;
         }
      }

      return src;
   }

   // ponte AWT -> NativeImage (1.21.1): via PNG para preservar os canais com fidelidade
   public static NativeImage toNativeImage(BufferedImage image) {
      try {
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         ImageIO.write(image, "png", out);
         return NativeImage.read(new ByteArrayInputStream(out.toByteArray()));
      } catch (IOException e) {
         throw new RuntimeException("Failed to convert BufferedImage to NativeImage", e);
      }
   }
}
