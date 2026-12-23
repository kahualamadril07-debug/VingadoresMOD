package com.fiskmods.heroes.common.compat;

/** Fiel a net.minecraft.world.MinecraftException (1.7.10). */
public class MinecraftException extends Exception {
   public MinecraftException() {
      super();
   }

   public MinecraftException(String message, Object... args) {
      super(message);
   }
}
