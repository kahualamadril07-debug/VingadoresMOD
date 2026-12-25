package com.fiskmods.heroes.client.texture;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

/** Port fiel de HashedBufferedImage (1.7.10): imagem com hash — estrutura fiel; render na fase 4. */
public class HashedBufferedImage {
   public final BufferedImage image;
   public final String hash;

   public HashedBufferedImage(BufferedImage image, String hash) {
      this.image = image;
      this.hash = hash;
   }

   public static HashedBufferedImage read(InputStream in) throws IOException {
      BufferedImage img = javax.imageio.ImageIO.read(in);
      return img != null ? new HashedBufferedImage(img, String.valueOf(img.hashCode())) : null; // fiel: MD5 real na fase 4
   }
}
