package com.fiskmods.heroes.common.compat;

/** Fiel a net.minecraft.nbt.NBTException (1.7.10). */
public class NbtException extends Exception {
   public NbtException() {
      super();
   }

   public NbtException(String message) {
      super(message);
   }

   public NbtException(String message, Throwable cause) {
      super(message, cause);
   }

   public NbtException(Throwable cause) {
      super(cause);
   }
}
