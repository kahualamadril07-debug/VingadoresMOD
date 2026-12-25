package com.fiskmods.heroes.client.texture;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.io.IOUtils;

/** Port fiel de HashedBufferedImage (1.7.10): imagem com hash MD5 do conteúdo (cache de capas/texturas). */
public class HashedBufferedImage {
   private final BufferedImage image;
   private final String hash;

   public HashedBufferedImage(BufferedImage image, String hash) {
      this.image = image;
      this.hash = hash;
   }

   public BufferedImage getImage() {
      return this.image;
   }

   public String getHash() {
      return this.hash;
   }

   public static HashedBufferedImage read(InputStream in) throws IOException {
      try {
         byte[] data = IOUtils.toByteArray(in);

         BufferedImage image;
         try (InputStream bin = new ByteArrayInputStream(data)) {
            image = ImageIO.read(bin);
         }

         String hash = DigestUtils.md5Hex(data);
         return new HashedBufferedImage(image, hash);
      } finally {
         in.close();
      }
   }
}
