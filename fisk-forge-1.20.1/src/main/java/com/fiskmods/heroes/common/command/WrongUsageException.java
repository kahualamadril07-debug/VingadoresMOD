package com.fiskmods.heroes.common.command;

/** Fiel a net.minecraft.command.WrongUsageException (1.7.10). */
public class WrongUsageException extends Exception {
   private final Object[] errorArgs;

   public WrongUsageException(String message, Object... args) {
      super(message);
      this.errorArgs = args;
   }

   public Object[] getErrorArgs() {
      return this.errorArgs;
   }
}
