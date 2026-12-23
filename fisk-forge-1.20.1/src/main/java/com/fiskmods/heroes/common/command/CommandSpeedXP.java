package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.type.DataManager;
import java.util.List;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.command.WrongUsageException;
import net.minecraft.server.level.ServerPlayer;

public class CommandSpeedXP extends CommandSH {
   public CommandSpeedXP() {
      super("speedxp", 2);
   }

   public void processCommand(ICommandSender commandSender, String[] args) {
      if (args.length <= 0) {
         throw new WrongUsageException("commands.speedxp.usage", new Object[0]);
      }

      String s = args[0];
      boolean level = s.endsWith("l") || s.endsWith("L");
      if (level && s.length() > 1) {
         s = s.substring(0, s.length() - 1);
      }

      int amount = parseInt(commandSender, s);
      boolean negative = amount < 0;
      if (negative) {
         amount *= -1;
      }

      ServerPlayer player;
      if (args.length > 1) {
         player = getPlayer(commandSender, args[1]);
      } else {
         player = getCommandSenderAsPlayer(commandSender);
      }

      if (level) {
         if (negative) {
            DataManager.addSpeedExperienceLevel(player, -amount);
            notifyOperators(commandSender, this, "commands.speedxp.success.negative.levels", new Object[]{amount, player.getCommandSenderName()});
         } else {
            DataManager.addSpeedExperienceLevel(player, amount);
            notifyOperators(commandSender, this, "commands.speedxp.success.levels", new Object[]{amount, player.getCommandSenderName()});
         }
      } else {
         if (negative) {
            throw new WrongUsageException("commands.speedxp.failure.widthdrawXp", new Object[0]);
         }

         DataManager.addSpeedExperience(player, amount);
         notifyOperators(commandSender, this, "commands.speedxp.success", new Object[]{amount, player.getCommandSenderName()});
      }
   }

   public List addTabCompletionOptions(ICommandSender commandSender, String[] args) {
      return args.length == 2 ? getListOfStringsMatchingLastWord(args, this.getAllUsernames()) : null;
   }

   public boolean isUsernameIndex(String[] args, int index) {
      return index == 1;
   }
}
