package com.fiskmods.heroes.client.compat;

/** Stub fiel de NoiseGeneratorOctaves (1.7.10). */
import java.util.Random;

public class NoiseGeneratorOctaves extends NoiseGenerator {
   public NoiseGeneratorOctaves(Random rand, int octaves) {
      super(octaves);
   }

   public double[] generateNoiseOctaves(double[] arr, int x, int y, int z, int sx, int sy, int sz, double a, double b, double c) {
      return arr == null ? new double[sx * sy * sz] : arr;
   }

   public double[] generateNoiseOctaves(double[] arr, int x, int z, int sx, int sz, double a, double b, double c) {
      return arr == null ? new double[sx * sz] : arr;
   }

   public double generateNoiseOctaves(int x, int z, int sx, int sz, double a, double b, double c) {
      return 0.0D;
   }
}
