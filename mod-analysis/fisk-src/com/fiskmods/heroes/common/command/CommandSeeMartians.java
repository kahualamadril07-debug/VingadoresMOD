package com.fiskmods.heroes.common.command;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.List;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;

public class CommandSeeMartians extends CommandSH {
   public CommandSeeMartians() {
      super("seemartians", 2);
   }

   public void func_71515_b(ICommandSender commandSender, String[] args) {
      if (args.length > 0) {
         EntityPlayerMP player = args.length >= 2 ? func_82359_c(commandSender, args[1]) : func_71521_c(commandSender);
         boolean flag = func_110662_c(commandSender, args[0]);
         Vars.PENETRATE_MARTIAN_INVIS.set(player, flag).sync();
         if (player != commandSender) {
            func_152374_a(commandSender, this, 1, "commands.seemartians.success.other", new Object[]{player.func_70005_c_(), flag});
         } else {
            func_152374_a(commandSender, this, 1, "commands.seemartians.success.self", new Object[]{flag});
         }
      } else {
         throw new WrongUsageException("commands.seemartians.usage", new Object[0]);
      }
   }

   public List func_71516_a(ICommandSender commandSender, String[] args) {
      return args.length == 1 ? func_71530_a(args, new String[]{"true", "false"}) : (args.length == 2 ? func_71530_a(args, this.getAllUsernames()) : null);
   }

   public boolean func_82358_a(String[] args, int index) {
      return index == 1;
   }
}
