package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import java.nio.charset.StandardCharsets;

/** Port fiel da ByteBufUtils (cpw.mods.fml 1.7.10) usada pelo mod. */
public class ByteBufUtils {

   public static String readUTF8String(ByteBuf buf) {
      return new String(readByteArray(buf), StandardCharsets.UTF_8);
   }

   public static void writeUTF8String(ByteBuf buf, String string) {
      writeByteArray(buf, string.getBytes(StandardCharsets.UTF_8));
   }

   public static byte[] readByteArray(ByteBuf buf) {
      int len = readVarInt(buf);
      byte[] array = new byte[len];
      buf.readBytes(array);
      return array;
   }

   public static void writeByteArray(ByteBuf buf, byte[] array) {
      writeVarInt(buf, array.length);
      buf.writeBytes(array);
   }

   public static int readVarInt(ByteBuf buf) {
      int i = 0;
      int j = 0;

      byte b0;
      do {
         b0 = buf.readByte();
         i |= (b0 & 127) << j++ * 7;
         if (j > 5) {
            throw new RuntimeException("VarInt too big");
         }
      } while ((b0 & 128) == 128);

      return i;
   }

   public static void writeVarInt(ByteBuf buf, int i) {
      while ((i & -128) != 0) {
         buf.writeByte(i & 127 | 128);
         i >>>= 7;
      }

      buf.writeByte(i);
   }
}
