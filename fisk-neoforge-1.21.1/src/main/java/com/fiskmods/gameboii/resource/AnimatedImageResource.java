// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.resource;

import com.fiskmods.gameboii.GameboiiMath;
import java.awt.image.BufferedImage;

public class AnimatedImageResource extends ImageResource {
   private float progress;

   public AnimatedImageResource(int width, int height, BufferedImage... data) {
      super(width, height, null);
      this.supplier = () -> data[Math.min(GameboiiMath.floor(this.progress * (data.length + 1)), data.length) % data.length];
   }

   public AnimatedImageResource frame(float f) {
      this.progress = f;
      return this;
   }
}
