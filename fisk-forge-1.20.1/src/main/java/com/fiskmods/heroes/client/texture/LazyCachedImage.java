package com.fiskmods.heroes.client.texture;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.connection.WebHelper;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class LazyCachedImage extends CachedImage {
   public LazyCachedImage() {
   }

   public void load(String path) throws MalformedURLException, IOException {
      BufferedImage image = null;
      if (WebHelper.isURL(path)) {
         image = ImageIO.read(new URL(path).openStream());
      } else {
         InputStream in = FiskHeroes.class.getResourceAsStream("/" + path);
         if (in != null) {
            image = ImageIO.read(in);
         }
      }

      this.location = mc.getTextureManager().getDynamicTextureLocation("image", new DynamicTexture(image));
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
