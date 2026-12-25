package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.FiskHeroes;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

/**
 * Port fiel de LazyCachedImage (1.7.10): carrega a imagem sob demanda (URL ou classpath).
 * WebHelper.isURL não existe ainda no port — checagem inline equivalente (lote utils).
 */
public class LazyCachedImage extends CachedImage {
   public LazyCachedImage() {
   }

   public void load(String path) throws MalformedURLException, IOException {
      BufferedImage image = null;
      if (path.startsWith("http://") || path.startsWith("https://")) {
         image = ImageIO.read(new URL(path).openStream());
      } else {
         InputStream in = FiskHeroes.class.getResourceAsStream("/" + path);
         if (in != null) {
            image = ImageIO.read(in);
         }
      }

      this.location = Minecraft.getInstance().getTextureManager().register("image", new DynamicTexture(TextureHelper.toNativeImage(image)));
      this.width = image.getWidth();
      this.height = image.getHeight();
   }

   public static CachedImage getOrLoad(String path) {
      return CachedImage.cache.computeIfAbsent(path, k -> {
         LazyCachedImage image = new LazyCachedImage();

         try {
            image.load(path);
         } catch (IOException e) {
            e.printStackTrace();
         }

         return image;
      });
   }
}
