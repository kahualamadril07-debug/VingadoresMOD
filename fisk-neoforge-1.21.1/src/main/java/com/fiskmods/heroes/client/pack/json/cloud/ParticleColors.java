package com.fiskmods.heroes.client.pack.json.cloud;

import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.util.RandomSource;

/** Port fiel de ParticleColors (1.7.10): mistura RGB das ParticleColor com aleatoriedade. */
public class ParticleColors {
   private final float[][] data = new float[3][2];

   public ParticleColors(ParticleColor[] color, RandomSource rand) {
      float[] r = new float[]{rand.nextFloat(), rand.nextFloat(), rand.nextFloat()};

      for (int i = 0; i < 3; i++) {
         ParticleColor c0 = color[i];
         ParticleColor c = color[c0.getter.apply(i)];

         for (int j = 0; j < 2; j++) {
            this.data[i][j] = c0.operation.apply(c.data[j][0] + c.data[j][1] * r[c.link]);
         }
      }
   }

   public float red(float f) {
      return this.get(0, f);
   }

   public float green(float f) {
      return this.get(1, f);
   }

   public float blue(float f) {
      return this.get(2, f);
   }

   private float get(int rgb, float f) {
      return FiskMath.lerp(this.data[rgb][0], this.data[rgb][1], f);
   }
}
