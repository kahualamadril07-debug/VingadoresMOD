package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.compat.IChatComponent;

/**
 * Port fiel da classe CommandBase (net.minecraft.command, 1.7.10) — mesma
 * logica de parsing de argumentos e mensagens de erro dos comandos do mod.
 */
public abstract class CommandBase implements ICommand {
   @Override
   public java.util.List<String> getCommandAliases() {
      return java.util.Collections.emptyList();
   }

   @Override
   public abstract String getCommandName();

   @Override
   public abstract String getCommandUsage(ICommandSender sender);

   @Override
   public abstract void processCommand(ICommandSender sender, String[] args);

   @Override
   public boolean canCommandSenderUseCommand(ICommandSender sender) {
      return sender.canCommandSenderUseCommand(this.getRequiredPermissionLevel(), this.getCommandName());
   }

   public int getRequiredPermissionLevel() {
      return 4;
   }

   @Override
   public java.util.List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
      return java.util.Collections.emptyList();
   }

   @Override
   public boolean isUsernameIndex(String[] args, int index) {
      return false;
   }

   @Override
   public int compareTo(ICommand other) {
      return this.getCommandName().compareTo(other.getCommandName());
   }

   // ---- helpers estaticos fiéis do 1.7.10 ----

   protected static IChatComponent getChatComponentFromNthArg(ICommandSender sender, String[] args, int index) {
      return new ChatComponentText(args[index]);
   }

   public static int parseInt(ICommandSender sender, String s) {
      try {
         return Integer.parseInt(s);
      } catch (NumberFormatException e) {
         throw new NumberFormatException("Invalid integer: " + s);
      }
   }

   public static int parseInt(ICommandSender sender, String s, int min) {
      return Math.max(min, parseInt(sender, s));
   }

   public static int parseIntWithMin(ICommandSender sender, String s, int min) {
      return parseInt(sender, s, min);
   }

   public static double parseDouble(ICommandSender sender, String s) {
      try {
         return Double.parseDouble(s);
      } catch (NumberFormatException e) {
         throw new NumberFormatException("Invalid double: " + s);
      }
   }

   public static double parseDouble(ICommandSender sender, String s, double min) {
      return Math.max(min, parseDouble(sender, s));
   }

   public static boolean parseBoolean(ICommandSender sender, String s) {
      if ("true".equals(s)) return true;
      if ("false".equals(s)) return false;
      throw new IllegalArgumentException("Invalid boolean: " + s);
   }

   protected static boolean doesStringStartWith(String original, String region) {
      return region.regionMatches(true, 0, original, 0, original.length());
   }

   public static String joinString(Object[] arr, int start) {
      StringBuilder sb = new StringBuilder();
      for (int i = start; i < arr.length; i++) {
         if (i > start) sb.append(" ");
         sb.append(arr[i]);
      }
      return sb.toString();
   }

   public static String joinString(java.util.Collection<?> collection, String separator) {
      StringBuilder sb = new StringBuilder();
      int i = 0;
      for (Object o : collection) {
         if (i++ > 0) sb.append(separator);
         sb.append(o);
      }
      return sb.toString();
   }
}
