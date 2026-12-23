package com.fiskmods.heroes.common.command;

/** Fiel a net.minecraft.command.CommandException (1.7.10). */
public class CommandException extends Exception {
   private final Object[] errorArgs;

   public CommandException(String message, Object... args) {
      super(message);
      this.errorArgs = args;
   }

   public Object[] getErrorArgs() {
      return this.errorArgs;
   }
}
