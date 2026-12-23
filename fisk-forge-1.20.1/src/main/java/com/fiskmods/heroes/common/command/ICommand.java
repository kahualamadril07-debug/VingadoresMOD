package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.compat.ICommandSender;

/** Port fiel da interface ICommand (net.minecraft.command, 1.7.10). */
public interface ICommand extends Comparable<ICommand> {
   String getCommandName();

   String getCommandUsage(ICommandSender sender);

   java.util.List<String> getCommandAliases();

   void processCommand(ICommandSender sender, String[] args);

   boolean canCommandSenderUseCommand(ICommandSender sender);

   java.util.List<String> addTabCompletionOptions(ICommandSender sender, String[] args);

   boolean isUsernameIndex(String[] args, int index);

   int compareTo(ICommand other);
}
