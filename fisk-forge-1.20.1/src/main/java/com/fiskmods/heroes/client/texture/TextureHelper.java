package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.IImageBuffer;
import com.fiskmods.heroes.client.compat.ThreadDownloadImageData;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.server.packs.resources.ResourceManager;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class TextureHelper {
   public static final ResourceLocation NULL_TEXTURE = new ResourceLocation("fiskheroes", "textures/null.png");
   public static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");
   public static final ResourceLocation MISSING_TEXTURE = new ResourceLocation("missingno");
   private static final Minecraft mc = Minecraft.getInstance();

   public TextureHelper() {
   }

   public static IIcon registerIcon(IIconRegister iconRegister, String key, TextureAtlasSprite value) {
      if (iconRegister instanceof TextureMap) {
         SHReflection.mapRegisteredSpritesField.get(iconRegister).put(key, value);
         return value;
      } else {
         return iconRegister.registerIcon(key);
      }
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

   public static boolean isBoundTexture(ResourceLocation location) {
      ITextureObject texture = mc.getTextureManager().getTexture(location);
      return texture != null && texture.getGlTextureId() == GL11.glGetInteger(32873);
   }

   public static ThreadDownloadImageData getDownloadImage(ResourceLocation location, String url) {
      return getDownloadImage(location, url, new TextureHelper.ImageBufferSimple());
   }

   public static ThreadDownloadImageData getDownloadImage(ResourceLocation location, String url, IImageBuffer buffer) {
      ITextureObject texture = mc.getTextureManager().getTexture(location);
      if (texture == null) {
         texture = new ThreadDownloadImageData(null, url, null, buffer);
         mc.getTextureManager().loadTexture(location, texture);
      }

      return (ThreadDownloadImageData)texture;
   }

   public static BufferedImage createCopy(BufferedImage image, int width, int height) {
      BufferedImage copy = new BufferedImage(width, height, 2);
      Graphics2D g = copy.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
      g.drawImage(image, 0, 0, width, height, null);
      g.dispose();
      return copy;
   }

   public static BufferedImage readImage(ResourceManager manager, ResourceLocation location) throws IOException {
      try (InputStream stream = manager.getResource(location).getInputStream()) {
         return ImageIO.read(stream);
      }
   }

   public static BufferedImage modifyTexture(BufferedImage src, BufferedImage other, TextureOperation operation) {
      int width = Math.max(src.getWidth(), other.getWidth());
      int height = Math.max(src.getHeight(), other.getHeight());
      src = createCopy(src, width, height);
      other = createCopy(other, width, height);
      int[] srcData = ((DataBufferInt)src.getRaster().getDataBuffer()).getData();
      int[] otherData = ((DataBufferInt)other.getRaster().getDataBuffer()).getData();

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
      int[] data = ((DataBufferInt)src.getRaster().getDataBuffer()).getData();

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
      int[] data = ((DataBufferInt)src.getRaster().getDataBuffer()).getData();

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

   @SideOnly(Side.CLIENT)
   public static class ImageBufferSimple implements IImageBuffer {
      public ImageBufferSimple() {
      }

      public BufferedImage parseUserSkin(BufferedImage image) {
         return image;
      }

      public void func_152634_a() {
      }
   }
}
