package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.type.DataManager;
import java.util.List;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;

public class CommandSpeedXP extends CommandSH {
   public CommandSpeedXP() {
      super("speedxp", 2);
   }

   public void func_71515_b(ICommandSender commandSender, String[] args) {
      if (args.length <= 0) {
         throw new WrongUsageException("commands.speedxp.usage", new Object[0]);
      }

      String s = args[0];
      boolean level = s.endsWith("l") || s.endsWith("L");
      if (level && s.length() > 1) {
         s = s.substring(0, s.length() - 1);
      }

      int amount = func_71526_a(commandSender, s);
      boolean negative = amount < 0;
      if (negative) {
         amount *= -1;
      }

      EntityPlayerMP player;
      if (args.length > 1) {
         player = func_82359_c(commandSender, args[1]);
      } else {
         player = func_71521_c(commandSender);
      }

      if (level) {
         if (negative) {
            DataManager.addSpeedExperienceLevel(player, -amount);
            func_152373_a(commandSender, this, "commands.speedxp.success.negative.levels", new Object[]{amount, player.func_70005_c_()});
         } else {
            DataManager.addSpeedExperienceLevel(player, amount);
            func_152373_a(commandSender, this, "commands.speedxp.success.levels", new Object[]{amount, player.func_70005_c_()});
         }
      } else {
         if (negative) {
            throw new WrongUsageException("commands.speedxp.failure.widthdrawXp", new Object[0]);
         }

         DataManager.addSpeedExperience(player, amount);
         func_152373_a(commandSender, this, "commands.speedxp.success", new Object[]{amount, player.func_70005_c_()});
      }
   }

   public List func_71516_a(ICommandSender commandSender, String[] args) {
      return args.length == 2 ? func_71530_a(args, this.getAllUsernames()) : null;
   }

   public boolean func_82358_a(String[] args, int index) {
      return index == 1;
   }
}
