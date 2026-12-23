package com.fiskmods.heroes.client.compat;

/** Stub fiel de NoiseGeneratorPerlin (1.7.10). */
import java.util.Random;

public class NoiseGeneratorPerlin extends NoiseGenerator {
   public NoiseGeneratorPerlin() { }

   public NoiseGeneratorPerlin(Random rand, int octaves) {
      super(octaves);
   }

   public double[] generateNoiseOctaves(double[] arr, int x, int y, int z, int sx, int sy, int sz, double a, double b, double c) {
      return arr == null ? new double[sx * sy * sz] : arr;
   }

   public double[] generateNoiseOctaves(double[] arr, int x, int z, int sx, int sz, double a, double b, double c) {
      return arr == null ? new double[sx * sz] : arr;
   }

   public double generateNoiseOctaves(double x, double y, double z) {
      return 0.0D;
   }
}
