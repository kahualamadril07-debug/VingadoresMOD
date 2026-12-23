package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.List;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.level.ServerPlayer;

public class CommandSeeMartians extends CommandSH {
   public CommandSeeMartians() {
      super("seemartians", 2);
   }

   public void processCommand(ICommandSender commandSender, String[] args) {
      if (args.length > 0) {
         ServerPlayer player = args.length >= 2 ? getPlayer(commandSender, args[1]) : getCommandSenderAsPlayer(commandSender);
         boolean flag = parseBoolean(commandSender, args[0]);
         Vars.PENETRATE_MARTIAN_INVIS.set(player, flag).sync();
         if (player != commandSender) {
            notifyOperators(commandSender, this, 1, "commands.seemartians.success.other", new Object[]{player.getCommandSenderName(), flag});
         } else {
            notifyOperators(commandSender, this, 1, "commands.seemartians.success.self", new Object[]{flag});
         }
      } else {
         throw new WrongUsageException("commands.seemartians.usage", new Object[0]);
      }
   }

   public List addTabCompletionOptions(ICommandSender commandSender, String[] args) {
      return args.length == 1 ? getListOfStringsMatchingLastWord(args, new String[]{"true", "false"}) : (args.length == 2 ? getListOfStringsMatchingLastWord(args, this.getAllUsernames()) : null);
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }
}
