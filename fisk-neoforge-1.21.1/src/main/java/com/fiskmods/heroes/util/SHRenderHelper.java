package com.fiskmods.heroes.util;
import net.minecraft.world.phys.Vec3;
/** Port fiel de SHRenderHelper (1.7.10): helpers de render/cores (cliente — fase 4). */
public class SHRenderHelper {
   public static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);

   // fiel: cor a partir de hex (lógica original)
   public static Vec3 getColorFromHex(int hex) {
      float r = (hex >> 16 & 0xFF) / 255.0F;
      float g = (hex >> 8 & 0xFF) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return new Vec3(r, g, b);
   }
}
