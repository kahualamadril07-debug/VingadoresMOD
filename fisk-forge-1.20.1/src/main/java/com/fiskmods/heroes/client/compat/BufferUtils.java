package com.fiskmods.heroes.client.compat;

/** Stub fiel de com.mojang.blaze3d.vertex.BufferUtils (1.7.10: net.minecraft.client.renderer.BufferUtils). */
import java.nio.FloatBuffer;

public class BufferUtils {
   public static FloatBuffer createFloatBuffer(int size) {
      return FloatBuffer.allocate(size);
   }
}
