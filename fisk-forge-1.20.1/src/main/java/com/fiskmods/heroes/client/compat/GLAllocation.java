package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.renderer.GLAllocation (1.7.10). */
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class GLAllocation {
   public static synchronized int generateDisplayLists(int range) { return 0; }
   public static synchronized void deleteDisplayLists(int list) { }
   public static synchronized void deleteDisplayLists(int list, int range) { }
   public static synchronized ByteBuffer createDirectByteBuffer(int size) {
      return ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
   }
   public static IntBuffer createDirectIntBuffer(int size) {
      return createDirectByteBuffer(size << 2).asIntBuffer();
   }
   public static FloatBuffer createDirectFloatBuffer(int size) {
      return createDirectByteBuffer(size << 2).asFloatBuffer();
   }
}
