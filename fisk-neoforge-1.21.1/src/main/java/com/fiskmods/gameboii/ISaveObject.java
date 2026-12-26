// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii;

import java.nio.ByteBuffer;

public interface ISaveObject {
   void read(ByteBuffer var1, int var2);

   void write(ByteBuffer var1);
}
