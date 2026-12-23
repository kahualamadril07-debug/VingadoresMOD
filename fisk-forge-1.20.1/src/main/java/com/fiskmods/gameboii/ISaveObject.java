package com.fiskmods.gameboii;

import java.nio.ByteBuffer;

public interface ISaveObject {
   void read(ByteBuffer var1, int var2);

   void write(ByteBuffer var1);
}
